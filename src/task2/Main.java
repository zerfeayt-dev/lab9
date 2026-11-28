package task2;

public class Main {
    private static final int BUFFER_CAPACITY = 10;
    private static final int PRODUCERS = 5;
    private static final int TRANSLATORS = 2;
    private static final int MESSAGES_TO_PRINT = 100;

    public static void main(String[] args) throws InterruptedException {
        RingBuffer<String> first = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> second = new RingBuffer<>(BUFFER_CAPACITY);

        for (int i = 1; i <= PRODUCERS; i++) {
            final int threadNumber = i;
            Thread producer = new Thread(() -> {
                int counter = 0;
                try {
                    while (true) {
                        counter++;
                        first.put("Потік № " + threadNumber + " згенерував повідомлення " + counter);
                    }
                } catch (InterruptedException ignored) {
                }
            }, "producer-" + i);
            producer.setDaemon(true);
            producer.start();
        }

        for (int i = 1; i <= TRANSLATORS; i++) {
            final int threadNumber = i;
            Thread translator = new Thread(() -> {
                try {
                    while (true) {
                        String message = first.take();
                        second.put("Потік № " + threadNumber + " переклав повідомлення: \"" + message + "\"");
                    }
                } catch (InterruptedException ignored) {
                }
            }, "translator-" + i);
            translator.setDaemon(true);
            translator.start();
        }

        for (int i = 1; i <= MESSAGES_TO_PRINT; i++) {
            System.out.println(i + ". " + second.take());
        }
    }
}
