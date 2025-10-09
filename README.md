Overview

Word Convergence is a Java-based semantic word game that combines natural language processing and vector mathematics. 
The user provides an initial word, the computer randomly selects another, and both attempt to find the “middle” word, which is defined as the the noun that lies semantically between the two, calculated using cosine similarity on GloVe word embeddings.

Methodology

Word Representation: Each word is represented as an INDArray vector loaded from a filtered GloVe embeddings file (filtered to get rid of pronouns and possesive adjectives).
Semantic Midpoint: The midpoint vector is calculated as the average of two word vectors. The computer searches the noun bank provided for the word with the highest cosine similarity to this midpoint.
Lemmatization: Stanford CoreNLP is used to normalize words to their lemma form. This allows for words such as "children" and "child" to be coutned as as the same word. 
Game Logic: User inputs a valid word (verified against the filtered GloVe list). The computer selects a random word. Both iteratively propose words until the similarity between the two exceeds a threshold (0.85) or 10 rounds are completed.

Dependencies

* Java 11+; 
* Maven; 
* ND4J (Deeplearning4j) — vector computation; 
* Stanford CoreNLP — lemmatization; 

Links to Resources and Files Used 
 * Top 10,000 English Nouns words: https://github.com/david47k/top-english-wordlists/blob/master/top_english_nouns_lower_100000.txt 
 * List of stopwrods src (to filter out from the top 10K nouns): https://gist.github.com/sebleier/554280
 * Glove 100 dimension vector word embedding model: [glove.2024.wikigiga.100d.zip](https://nlp.stanford.edu/data/wordvecs/glove.2024.wikigiga.100d.zip) 


Author

Aila Jahromi
Project demonstrating applied natural language processing and vector semantics using Java and ND4J. Inspired by the viral social media word association game commonly referred to as "Got it". 
