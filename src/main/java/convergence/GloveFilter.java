package convergence; 

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * this class filters out the ~400k glove words to just the 
 * most common 10k nouns that will be used for the Convergence game
 * 10k words src: https://github.com/david47k/top-english-wordlists/blob/master/top_english_nouns_lower_100000.txt
 * stopwrods src: https://gist.github.com/sebleier/554280 
 */
public class GloveFilter {
    public static int filterGlove(String glovePath, String nounPath,  
                    String stopwordPath, String outputPath) throws IOException {
        
        InputStream nounStream = GloveFilter.class.getResourceAsStream(nounPath);
        InputStream gloveStream = GloveFilter.class.getResourceAsStream(glovePath); 
        InputStream stopwordStream = GloveFilter.class.getResourceAsStream(stopwordPath); 

        if (nounStream == null || gloveStream == null 
            || stopwordStream == null) {
            throw new FileNotFoundException("Files not found"); 
        }
        int filterCount = 0; 
        try (BufferedReader nounReader = 
                new BufferedReader(new InputStreamReader(nounStream)); 
            BufferedReader gloveReader = 
                new BufferedReader(new InputStreamReader(gloveStream));
            BufferedReader stopwordReader = 
                new BufferedReader(new InputStreamReader(stopwordStream)); 
            PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(outputPath)))) {
            Set<String> stopwords = new HashSet<>(); 
            Set<String> nouns = new HashSet<>(); 
            String line; 
            // make a set of strings of all stopwords
            while((line = stopwordReader.readLine()) != null) {
                stopwords.add(line.trim()); 
            }
            // make a set of strings of all 10k nouns, then remove the stopwords
            while ((line = nounReader.readLine()) != null) {
                nouns.add(line.trim()); 
            }
            nouns.removeAll(stopwords);  
            // populate the outputPath to be the gloVe of filtered nouns
            while ((line = gloveReader.readLine()) != null) {
                String[] tokens = line.split(" ");
                String word = tokens[0].trim(); 
                if (nouns.contains(word)) {
                    writer.println(line);
                    filterCount++; 
                }
            }
        }
        return filterCount; 
    }

    public static void main(String[] arg) throws IOException {
        
        int count = filterGlove("/wiki_giga_2024_100_MFT20_vectors_seed_2024_alpha_0.75_eta_0.05.050_combined.txt", "/nouns.txt", "/stopwords.txt", "filteredNouns.txt"); 
        System.out.println("Filtered glove saved to filteredNouns.txt with " 
                            + count + " words"); 
    }
}