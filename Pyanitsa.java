import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// ПРАВИЛА КАРТОЧНОЙ ИГРЫ "ПЬЯНИЦА". Игрок против компьютера. Колода 52 карты делится пополам. Каждый ход оба кладут по одной карте. У кого старше - забирает обе. При равенстве - ВОЙНА: по 3 карты рубашкой вниз, 4-я решает спор.

public class Pyanitsa {

    // Расписываем масти карт
    static class Card {
        int value;   // сила карты: 2..10 числа, 11=Валет, 12=Дама, 13=Король, 14=Туз
        String suit; // масть

        Card(int value, String suit) {
            this.value = value;
            this.suit = suit;
        }

        String name() {
            if (value == 11) return "В";
            if (value == 12) return "Д";
            if (value == 13) return "К";
            if (value == 14) return "Т";
            return "" + value;
        }

        // Печатаем карту
        public String toString() {
            return name() + suit;
        }
    }

    // PLAYER - игрок (человек или компьютер). Его колода - это ОЧЕРЕДЬ (Queue) на базе LinkedList: карту берём из начала (removeFirst), выигранные кладём в конец (addLast)

    static class Player {
        String name;
        LinkedList<Card> hand = new LinkedList<Card>();

        Player(String name) {
            this.name = name;
        }

        void takeCard(Card c) {   // карта кладется вниз колоды
            hand.addLast(c);
        }

        Card playCard() {         // чтобы брать карту сверху колоды
            return hand.removeFirst();
        }

        int howMany() {           // сколько карт осталось в колоде у игроков
            return hand.size();
        }
    }

    //GAME - вся логика игры (без графики)
    static class Game {
        Player computer = new Player("Компухтер");
        Player human = new Player("Вы");
        int round = 0; // номер раунда

        // начать заново: собрать колоду, перемешать и раздать пополам
        void newGame() {
            computer = new Player("Компухтер");
            human = new Player("Вы");
            round = 0;

            // создаем класическую колоду из 52 карт
            ArrayList<Card> deck = new ArrayList<Card>();
            String[] suits = {"♥", "♦", "♣", "♠"};
            for (int v = 2; v <= 14; v++) {
                for (int s = 0; s < 4; s++) {
                    deck.add(new Card(v, suits[s]));
                }
            }
            Collections.shuffle(deck); // мешаем колоду

            // раздаём по очереди: чётные игроку, нечётные компьютеру
            for (int i = 0; i < deck.size(); i++) {
                if (i % 2 == 0) human.takeCard(deck.get(i));
                else computer.takeCard(deck.get(i));
            }
        }

        //Суть игры: compShown и humanShown - счетчик, в который складываем карты игрока и компьютера, чтобы потом показать на столе
        // возвращает: 1 - выиграл человек, 2 - компьютер, 0 - игру нельзя продолжать
        int playRound(ArrayList<Card> compShown, ArrayList<Card> humanShown) {
            round = round + 1;

            // проверяем, есть ли вообще карты у игроков
            if (human.howMany() == 0) {
                round = round - 1; // раунд не состоялся, не считаем его
                return 2;
            }
            if (computer.howMany() == 0) {
                round = round - 1;
                return 1;
            }

            Card compCard = computer.playCard();
            Card humanCard = human.playCard();
            compShown.add(compCard);
            humanShown.add(humanCard);

            // пока карты равны - продолжается "ВОЙНА"
            while (compCard.value == humanCard.value) {
                // если у игрока не осталось карт для войны - он проиграл
                if (human.howMany() == 0) return 2;
                if (computer.howMany() == 0) return 1;

                compCard = warCards(computer, compShown);
                humanCard = warCards(human, humanShown);
            }

            // победитель забирает ВСЕ карты со стола в конец своей колоды
            ArrayList<Card> allCards = new ArrayList<Card>();
            allCards.addAll(compShown);
            allCards.addAll(humanShown);
            Collections.shuffle(allCards); // мешаем взятые карты, чтобы игра не зациклилась

            if (humanCard.value > compCard.value) {
                for (Card c : allCards) human.takeCard(c);
                return 1;
            } else {
                for (Card c : allCards) computer.takeCard(c);
                return 2;
            }
        }

        // карты для войны: 3 кладём рубашкой вверх, последняя - лицом вверх
        Card warCards(Player p, ArrayList<Card> shown) {
            int faceDown = 3;
            if (p.howMany() < 4) faceDown = p.howMany() - 1; // если карт будет мало, то кладём сколько есть у игрока

            for (int i = 0; i < faceDown; i++) {
                shown.add(p.playCard()); // рубашкой вниз
            }
            Card faceUp = p.playCard();
            shown.add(faceUp);
            return faceUp;
        }
    }

    // графика
    static class Window extends JFrame {
        Game game = new Game();

        JLabel roundLabel = new JLabel("Раунд: 0");
        JLabel messageLabel = new JLabel("Нажмите \"Взять карту\", для додепа");
        JLabel compCountLabel = new JLabel();
        JLabel humanCountLabel = new JLabel();
        JButton takeButton = new JButton("Взять карту");
        JButton newGameButton = new JButton("Нью гейм");

        JPanel tablePanel = new JPanel(new GridLayout(2, 6, 5, 5));

        // данные для анимации
        ArrayList<Card> compShownCards = null;
        ArrayList<Card> humanShownCards = null;
        int shownPairs = 0;   // сколько пар карт уже показали
        int roundWinner = 0;  // кто выиграл текущий раунд
        javax.swing.Timer timer = null;
        boolean animationRunning = false;
        boolean gameOver = false;

        Window() {
            setTitle("Пьяница");
            setSize(950, 620);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null); // окно по центру экрана

            game.newGame();

            // верхняя панель: счётчик раундов и сообщения игроку
            JPanel top = new JPanel(new GridLayout(1, 3));
            top.add(roundLabel);
            messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            top.add(messageLabel);
            top.add(new JLabel("")); // заглушка, чтобы было ровно 3 ячейки
            add(top, BorderLayout.NORTH);

            // столик
            tablePanel.setBackground(new Color(0, 110, 60));
            JPanel center = new JPanel(new BorderLayout());
            JLabel tableTitle = new JLabel("СТОЛ", SwingConstants.CENTER);
            tableTitle.setForeground(Color.WHITE);
            tableTitle.setFont(new Font("Serif", Font.BOLD, 20));
            center.setBackground(new Color(0, 110, 60));
            center.add(tableTitle, BorderLayout.NORTH);
            center.add(tablePanel, BorderLayout.CENTER);
            add(center, BorderLayout.CENTER);

            // колоды по бокам для игрока и компьютера
            add(makeDeckSide(false), BorderLayout.WEST);
            add(makeDeckSide(true), BorderLayout.EAST);

            //кнопки внизу
            JPanel bottom = new JPanel();
            bottom.add(takeButton);
            bottom.add(newGameButton);
            add(bottom, BorderLayout.SOUTH);

            takeButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    takeTurn();
                }
            });

            newGameButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    startNewGame();
                }
            });

            updateTable();
            updateDecks();
        }

        // панель с колодой сбоку (одна и та же для обоих игроков)
        JPanel makeDeckSide(final boolean isHuman) {
            JPanel side = new JPanel();
            side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

            JLabel deck = new JLabel("КОЛОДА", SwingConstants.CENTER);
            deck.setPreferredSize(new Dimension(110, 150));
            deck.setFont(new Font("Serif", Font.BOLD, 14));
            deck.setOpaque(true);
            deck.setBackground(new Color(25, 60, 130));
            deck.setForeground(Color.WHITE);
            deck.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            deck.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel count = new JLabel("", SwingConstants.CENTER);
            count.setAlignmentX(Component.CENTER_ALIGNMENT);

            if (isHuman) {
                humanCountLabel = count;
                deck.setText("Ваши карты");  // клик по своей колоде тоже запускает ход
                deck.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        if (takeButton.isEnabled()) takeTurn();
                    }
                });
            } else {
                compCountLabel = count;
                deck.setText("Карты компика");
            }

            side.add(Box.createVerticalGlue());
            side.add(deck);
            side.add(Box.createVerticalStrut(5));
            side.add(count);
            side.add(Box.createVerticalGlue());
            return side;
        }

        // игрок нажал кнопку (или кликнул по своей колоде)
        void takeTurn() {
            // защита от двойного нажатия и от игры после победы
            if (animationRunning || gameOver) return;

            compShownCards = new ArrayList<Card>();
            humanShownCards = new ArrayList<Card>();
            roundWinner = game.playRound(compShownCards, humanShownCards);

            // если карт на столе нет (у кого-то кончились карты в начале хода), анимацию запускать не нужно - сразу показываем результат
            if (compShownCards.size() == 0) {
                showResult(true);
                return;
            }

            shownPairs = 1;
            updateTable();
            Toolkit.getDefaultToolkit().beep(); // звук

            animationRunning = true;
            takeButton.setEnabled(false);
            messageLabel.setText("Раскидываем картишки...");
            stopTimer();

            timer = new javax.swing.Timer(500, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    if (shownPairs >= compShownCards.size()) {
                        stopTimer();
                        showResult(false);
                        return;
                    }

                    shownPairs = shownPairs + 1;
                    updateTable();
                    Toolkit.getDefaultToolkit().beep();

                    // если показали все пары - завершаем раунд
                    if (shownPairs >= compShownCards.size()) {
                        stopTimer();
                        showResult(false);
                    }
                }
            });
            timer.start();
        }

        void stopTimer() {
            if (timer != null) {
                timer.stop();
                timer = null;
            }
        }

        // показываем результат раунда (вызывается после анимации или сразу)
        void showResult(boolean instant) {
            animationRunning = false;

            // если карт на столе не было - значит, у кого-то кончились карты
            if (compShownCards == null || compShownCards.size() == 0) {
                endGame();
                return;
            }

            int taken = compShownCards.size() + humanShownCards.size();
            String warText = "";
            if (compShownCards.size() > 1) warText = "война!";

            if (roundWinner == 1) {
                messageLabel.setText(warText + "Вы выиграли раунд и забрали " + taken + " карт(ы)!");
            } else {
                messageLabel.setText(warText + "Компухтер забрал " + taken + " карт(ы)!");
            }

            roundLabel.setText("Раунд: " + game.round);
            updateDecks();

            // если у кого-то не осталось карт - игра окончена
            if (game.human.howMany() == 0 || game.computer.howMany() == 0) {
                endGame();
            } else {
                takeButton.setEnabled(true);
            }
        }

        // конец игры: объявляем победителя и блокируем кнопку
        void endGame() {
            gameOver = true;
            takeButton.setEnabled(false);
            if (game.human.howMany() == 0) {
                messageLabel.setText("ИГРА ОКОНЧЕНА. Победил компухтер! Нажмите \"Нью гейм\".");
            } else {
                messageLabel.setText("ИГРА ОКОНЧЕНА. Вы победили! Нажмите \"Нью гейм\".");
            }
        }

        // нарисовать одну карту на столе
        JLabel makeCardLabel(Card c, boolean faceUp) {
            JLabel l = new JLabel();
            l.setPreferredSize(new Dimension(80, 110));
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("Serif", Font.BOLD, 28));
            l.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            l.setOpaque(true);
            if (faceUp) {
                l.setText(c.toString());
                if (c.suit.equals("♥") || c.suit.equals("♦")) l.setForeground(Color.RED);
                else l.setForeground(Color.BLACK);
                l.setBackground(Color.WHITE);
            } else {
                l.setText(" "); // рубашка
                l.setForeground(Color.WHITE);
                l.setBackground(new Color(25, 60, 130));
            }
            return l;
        }

        // перерисовать стол: верхний ряд - карты компьютера, нижний - игрока
        void updateTable() {
            tablePanel.removeAll();

            if (compShownCards != null) {
                for (int i = 0; i < 6; i++) {
                    if (i < shownPairs) {
                        // каждая 4-я карта (0-я, 4-я, 8-я...) лежит лицом вверх, остальные - рубашкой
                        boolean faceUp = (i % 4 == 0);
                        tablePanel.add(makeCardLabel(compShownCards.get(i), faceUp));
                    } else {
                        tablePanel.add(new JLabel("   ")); 
                    }
                }
            } else {
                // стол пустой - просто 6 пустых ячеек
                for (int i = 0; i < 6; i++) tablePanel.add(new JLabel("   "));
            }

            if (humanShownCards != null) {
                for (int i = 0; i < 6; i++) {
                    if (i < shownPairs) {
                        boolean faceUp = (i % 4 == 0);
                        tablePanel.add(makeCardLabel(humanShownCards.get(i), faceUp));
                    } else {
                        tablePanel.add(new JLabel(""));
                    }
                }
            } else {
                for (int i = 0; i < 6; i++) tablePanel.add(new JLabel("  "));
            }

            tablePanel.revalidate();
            tablePanel.repaint();
        }

        // обновить счётчики карт у колод
        void updateDecks() {
            compCountLabel.setText("Карт: " + game.computer.howMany());
            humanCountLabel.setText("Карт: " + game.human.howMany());
        }

        // кнопка "Нью гейм"
        void startNewGame() {
            stopTimer();

            animationRunning = false;
            gameOver = false;
            compShownCards = null;
            humanShownCards = null;
            shownPairs = 0;
            roundWinner = 0;

            game.newGame();
            messageLabel.setText("Новая игра! Нажмите \"Взять карту\" для додепа.");
            roundLabel.setText("Раунд: 0");
            takeButton.setEnabled(true);
            updateTable();
            updateDecks();
        }
    }

    public static void main(String[] args) {
        new Window().setVisible(true);
    }
}
