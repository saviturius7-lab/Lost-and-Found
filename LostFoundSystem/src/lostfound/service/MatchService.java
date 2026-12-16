package lostfound.service;

import lostfound.model.ItemRecord;
import lostfound.storage.RecordStore;

public class MatchService {
    private ItemRecord[] candidates = new ItemRecord[RecordStore.CAPACITY];
    private int[] scores = new int[RecordStore.CAPACITY];
    private int foundCount;

    // Explainable score: same item type +3; each distinct shared description word +1;
    // same location text (our simple definition of nearby) +2. Scores are sorted high to low.
    public void findMatches(RecordStore store, ItemRecord source, String wantedKind) {
        foundCount = 0;
        for (int i = 0; i < store.getCount(); i++) {
            ItemRecord other = store.get(i);
            if (other == source || !other.getKind().equals(wantedKind)) continue;
            int score = score(source, other);
            if (score > 0) insert(other, score);
        }
        if (foundCount == 0) System.out.println("No potential matches found.");
        for (int i = 0; i < foundCount; i++) {
            System.out.println("Match score: " + scores[i]);
            candidates[i].display();
        }
    }

    public int score(ItemRecord a, ItemRecord b) {
        int score = 0;
        if (a.getItemType().trim().equalsIgnoreCase(b.getItemType().trim())) score += 3;
        if (a.getLocation().trim().equalsIgnoreCase(b.getLocation().trim())) score += 2;
        String[] words = a.getDescription().toLowerCase().split("[^a-z0-9]+");
        String[] otherWords = b.getDescription().toLowerCase().split("[^a-z0-9]+");
        for (int i = 0; i < words.length; i++) {
            if (words[i].length() <= 2) continue;
            boolean alreadyCounted = false;
            for (int j = 0; j < i; j++) {
                if (words[i].equals(words[j])) {
                    alreadyCounted = true;
                    break;
                }
            }
            if (!alreadyCounted && containsWord(otherWords, words[i])) score++;
        }
        return score;
    }

    private boolean containsWord(String[] words, String target) {
        for (int i = 0; i < words.length; i++) {
            if (target.equals(words[i])) return true;
        }
        return false;
    }

    private void insert(ItemRecord item, int score) {
        int pos = foundCount;
        while (pos > 0 && scores[pos - 1] < score) {
            scores[pos] = scores[pos - 1];
            candidates[pos] = candidates[pos - 1];
            pos--;
        }
        scores[pos] = score;
        candidates[pos] = item;
        foundCount++;
    }
}
