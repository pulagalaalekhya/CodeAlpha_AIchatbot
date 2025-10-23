// ChatBot.java
import java.io.*;
import java.util.*;

public class ChatBot {
    private Map<String, String> knowledge = new LinkedHashMap<>();
    private Scanner sc = new Scanner(System.in);
    private static final String KB = "kb.txt";

    public static void main(String[] args) {
        new ChatBot().start();
    }

    public ChatBot() {
        loadKB();
        // seed some responses
        knowledge.putIfAbsent("hello", "Hello! How can I help you?");
        knowledge.putIfAbsent("hi", "Hi there! What can I do for you?");
        knowledge.putIfAbsent("how are you", "I'm a program, but thanks for asking! How can I help?");
        knowledge.putIfAbsent("what is your name", "I am CodeAlphaBot - a simple Java chatbot.");
        knowledge.putIfAbsent("bye", "Goodbye! Have a nice day.");
    }

    private void start() {
        System.out.println("ChatBot ready (type 'exit' to quit, 'teach' to add Q/A).");
        while (true) {
            System.out.print("You: ");
            String in = sc.nextLine().trim();
            if (in.equalsIgnoreCase("exit")) { saveKB(); System.out.println("Bye!"); break; }
            if (in.equalsIgnoreCase("teach")) { teach(); continue; }
            String resp = respond(in);
            System.out.println("Bot: " + resp);
        }
    }

    private String respond(String input) {
        String norm = input.toLowerCase();
        // exact or contains match
        for (Map.Entry<String,String> e : knowledge.entrySet()) {
            String q = e.getKey().toLowerCase();
            if (norm.equals(q) || norm.contains(q) || q.contains(norm)) return e.getValue();
        }
        // keyword matching
        if (norm.contains("price") || norm.contains("cost")) return "I don't have live prices, but I can simulate or explain how to fetch prices.";
        if (norm.contains("java") || norm.contains("program")) return "I can help with code examples. What do you want to build?";
        // small fuzzy: check similarity by tokens
        String best = null; int bestScore = 0;
        Set<String> tokens = new HashSet<>(Arrays.asList(norm.split("\\W+")));
        for (String q : knowledge.keySet()) {
            Set<String> qt = new HashSet<>(Arrays.asList(q.toLowerCase().split("\\W+")));
            int score = 0;
            for (String t : tokens) if (qt.contains(t)) score++;
            if (score > bestScore) { bestScore = score; best = q; }
        }
        if (bestScore >= 1) return knowledge.get(best);
        return "Sorry, I don't understand. You can type 'teach' to teach me a new question and answer.";
    }

    private void teach() {
        System.out.print("Enter the user question (short): ");
        String q = sc.nextLine().trim();
        if (q.isEmpty()) { System.out.println("Empty question."); return; }
        System.out.print("Enter the bot's answer: ");
        String a = sc.nextLine().trim();
        if (a.isEmpty()) { System.out.println("Empty answer."); return; }
        knowledge.put(q, a);
        System.out.println("Learned.");
    }

    private void loadKB() {
        File f = new File(KB);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                int sep = line.indexOf("||");
                if (sep > 0) {
                    String q = line.substring(0, sep);
                    String a = line.substring(sep + 2);
                    knowledge.put(q, a);
                }
            }
        } catch (IOException e) { System.out.println("KB load failed."); }
    }

    private void saveKB() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(KB))) {
            for (Map.Entry<String,String> e : knowledge.entrySet()) {
                pw.println(e.getKey() + "||" + e.getValue());
            }
        } catch (IOException e) { System.out.println("KB save failed."); }
    }
}