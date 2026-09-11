package com.slotsaloon.mobile.security.audit;

import java.util.ArrayList;
import java.util.List;

public class MerkleTree {
    private final List<String> mLeaves;
    private String mRoot;

    public MerkleTree(List<String> leaves) {
        mLeaves = new ArrayList<>(leaves);
        buildTree();
    }

    private void buildTree() {
        if (mLeaves.isEmpty()) {
            mRoot = Sha256Hasher.hash("GENESIS_EMPTY_TREE");
            return;
        }

        List<String> currentLevel = new ArrayList<>(mLeaves);
        while (currentLevel.size() > 1) {
            List<String> nextLevel = new ArrayList<>();
            for (int i = 0; i < currentLevel.size(); i += 2) {
                String left = currentLevel.get(i);
                String right = (i + 1 < currentLevel.size()) ? currentLevel.get(i + 1) : left;
                nextLevel.add(Sha256Hasher.hash(left + right));
            }
            currentLevel = nextLevel;
        }
        mRoot = currentLevel.get(0);
    }

    public String getRoot() {
        return mRoot;
    }

    public boolean verifyLeaf(String leafHash) {
        return mLeaves.contains(leafHash);
    }
}
