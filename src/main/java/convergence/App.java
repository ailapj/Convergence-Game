package convergence;

import java.io.*; 
import java.nio.file.*; 
import java.util.*; 
import org.nd4j.linalg.api.ndarray.INDArray; 
import org.nd4j.linalg.factory.Nd4j; 
import edu.stanford.nlp.pipeline.*;
import edu.stanford.nlp.ling.*;



public class App {
    private static StanfordCoreNLP pipeline;
    static Map<String, INDArray> embeddings; 
    static Set<String> usedWords = new HashSet<>(); 
    static private double threshold = 0.85; 

    /**
     * initializing the CoreNLP pipeline 
     */
    static {
    Properties props = new Properties();
    props.setProperty("annotators", "tokenize,ssplit,pos,lemma");
    pipeline = new StanfordCoreNLP(props);
    }

    /**
     * loading the embeddings from the filtered GloVe list into a map 
     * @param glovePath path of the filtered GloVe list
     * @return the GloVe path into (word, vector) Map format 
     * @throws IOException 
     */
    public App(String glovePath) throws IOException {
        InputStream gloveStream = GloveFilter.class.getResourceAsStream(glovePath);
        if (gloveStream == null) {
            throw new FileNotFoundException("File not found"); 
        }
        Map<String, INDArray> vectorsMap = new HashMap<>(); 

        try(BufferedReader reader = new BufferedReader(new InputStreamReader(gloveStream))) {
            String line; 
            while((line = reader.readLine()) != null) {
                String[] tokens = line.split(" ");
                String word = tokens[0]; 
                float[] floats = new float[tokens.length - 1]; 
                for (int i = 1; i < tokens.length; ++i) {
                    floats[i - 1] = Float.parseFloat(tokens[i]); 
                }
                INDArray vector = Nd4j.create(floats); 
                vectorsMap.put(word, vector); 
            }
        }
        App.embeddings = vectorsMap; 
    }

    /**
     * function used in the first round to have the computer pick a random word
     * @return
     */
    private String randomWord() {
        Random r = new Random();
        List<String> wordList = new ArrayList<>(embeddings.keySet()); 
        String word = wordList.get(r.nextInt(wordList.size()));
        return word; 
    } 

    /**
     * method that finds the semantically middle word of two given words, 
     * in other words, the main function of the game that "converges" the words
     * @param word1 word 1, given by the user 
     * @param word2 word 2, given by the computer 
     * @return the word that is the convergence of the two words semantically 
     */
    private static String middleWord(String word1, String word2) {
        INDArray v1 = embeddings.get(word1); 
        INDArray v2 = embeddings.get(word2);
        INDArray average = (v1.add(v2)).div(2);
        String middle = null; 
        double bestSim = -1; 
        for(Map.Entry<String, INDArray> word : embeddings.entrySet()) {
            String option = word.getKey();
            if (option.equals(word1) || option.equals(word2) ||
                    usedWords.contains(option) ||
                    usedWords.contains(lemmatize(option))) {
                continue;
            }
            double sim = cosineSimilarity(average, word.getValue()); 
            if (sim > bestSim) {
                bestSim = sim; 
                middle = option; 
            }
        } 
        return middle; 
    }

    /**
     * cosine similarity helper method 
     * @param word1 word 1 used in the game
     * @param word2 word 2 used in the game
     * @return the cosine simiarlity between the two words 
     */
    private static double cosineSimilarity(INDArray v1, INDArray v2) {
        double dot = v1.mul(v2).sumNumber().doubleValue(); 
        double norm1 = v1.norm2Number().doubleValue(); 
        double norm2 = v2.norm2Number().doubleValue(); 
        return dot/(norm1 *norm2); 
    }

    /**
     * method verifying the input of the user is in the list of acceptable words
     * @param word word given by the user
     * @return true if verified, false otherwise 
     */
    private static boolean verifyUserWord(String word){
        if(embeddings.containsKey(word)) {
            return true; 
        }
        return false; 
    }

    private static String lemmatize(String word) {
        CoreDocument doc = new CoreDocument(word); 
        pipeline.annotate(doc);
        return doc.tokens().get(0).lemma(); 
    }
    /**
     * method that checks to see if the two words are a close enough match
     * @param word1 word 1 given by the user 
     * @param word2 word 2 given by the computer
     * @return true if the two words are close enough to win, false otherwise 
     */
    public static boolean match(String word1, String word2) {
        String lemm1 = lemmatize(word1); 
        String lemm2 = lemmatize(word2); 
        double sim = cosineSimilarity(embeddings.get(lemm1), embeddings.get(lemm2)); 
        if (lemm1.equals(lemm2) || sim >= threshold) {
            return true; 
        }
        return false; 

    }

    /**
     * main method used to initiate the game and take user input 
     * @param arg main method arg
     * @throws IOException if any other function used throws exception
     */
    public static void main(String[] arg) throws IOException{
        App newGame = new App("/filteredNouns.txt");
        //first round
        Scanner scn = new Scanner(System.in); 
        System.out.println("Enter a noun");
        String userWord = scn.nextLine();
        while (!verifyUserWord(userWord)) {
            System.out.println("Word not found, try again");
            userWord = scn.nextLine(); 
        }
        usedWords.add(userWord); 
        usedWords.add(lemmatize(userWord)); 
        String computerWord = newGame.randomWord(); 
        usedWords.add(computerWord); 
        usedWords.add(lemmatize(computerWord)); 
        int counter; 
        for(counter = 1; counter <= 10; ++counter){
            if(match(userWord, computerWord)) {
                System.out.println
                ("The computer word was " + computerWord + 
                ". Words are either close enough or the same, you Won!");
                break; 
            }
            System.out.println("Round " + counter + " of 10. Your word: " + userWord 
                + " and Computer word:" + computerWord + 
                ". Now enter a word that is in the middle");
            computerWord = middleWord(userWord, computerWord); 
            userWord = scn.nextLine();
            while (!verifyUserWord(userWord)) {
                System.out.println("Word not found, try again");
                userWord = scn.nextLine(); 
            }
            usedWords.add(userWord); 
            usedWords.add(computerWord); 
            System.out.println("The computer calculated word is " + 
                    computerWord); 
        }
        if(match(userWord, computerWord) && (counter == 10)) {
                System.out.println
                ("Words are either close enough or the same, you Won!");
        } else {
            System.out.println
                ("Rounds are up, you lost :(");
        }
        scn.close();
    
    }



}



