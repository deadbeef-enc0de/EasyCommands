package net.mctitan.commands.data;

import java.util.List;
import java.util.LinkedList;
import java.util.HashMap;

public class Trie {
    static final HashMap<Character,Integer> indices = new HashMap<>();
    
    private static void add(char c) {
        indices.put(c, indices.size());
    }
    
    public static boolean valid(String str) {
        for(int i = 0; i < str.length(); ++i) {
            if(!indices.containsKey(str.charAt(i))) {
                return false;
            }
        }
        
        return true;
    }
    
    static {
        for(char c = 'a'; c <= 'z'; ++c) {
            add(c);
        }

        for(char c = 'A'; c <= 'Z'; ++c) {
            add(c);
        }
        
        for(char c = '0'; c <= '9'; ++c) {
            add(c);
        }
        
        add('-');
        add('_');
    }
    
    TrieNode root;
    
    public Trie() {
        root = new TrieNode("");
    }
    
    public void add(String str) {
        change(str, true);
    }
    
    public void remove(String str) {
        change(str, false);
    }
    
    private void change(String str, boolean exists) {
        TrieNode node = root;
        TrieNode next;
        char c;
        
        for(int i = 0; i < str.length(); ++i) {
            c = str.charAt(i);
            next = node.get(c);
            
            if(next == null) {
                node.set(c, next = new TrieNode(node.location+c));
            }
            node = next;
        }
        
        node.exists = exists;
    }
    
    public boolean check(String str) {
        TrieNode node = root;
        TrieNode next;
        char c;
        
        for(int i = 0; i < str.length(); ++i) {
            c = str.charAt(i);
            next = node.get(c);
            
            if(next == null) {
                return false;
            }
            
            node = next;
        }
        
        return node.exists;
    }
    
    public List<String> match(String str) {
        List<String> ret = new LinkedList<>();

        TrieNode node = root;
        TrieNode next;
        char c;
        
        for(int i = 0; i < str.length(); ++i) {
            c = str.charAt(i);
            next = node.get(c);
            if(next == null) {
                return ret;
            }
            node = next;
        }
        
        LinkedList<TrieNode> queue = new LinkedList<>();
        queue.add(node);
        while(!queue.isEmpty()) {
            node = queue.removeFirst();
            if(node.exists) {
                ret.add(node.location);
            }
            for(TrieNode n : node.next) {
                if(n != null) {
                    queue.add(n);
                }
            }
        }
        
        return ret;
    }
    
    private class TrieNode {
        TrieNode[] next;
        boolean exists;
        String location;
        
        public TrieNode(String location) {
            next = new TrieNode[indices.size()];
            exists = false;
            this.location = location;
        }
        
        public int index(char c) {
            if(indices.containsKey(c)) {
                return indices.get(c);
            }
            return -1;
        }
        
        public TrieNode get(char c) {
            int index = index(c);
            if(index == -1) {
                return null;
            }
            
            return next[index];
        }
        
        public void set(char c, TrieNode node) {
            int index = index(c);
            if(index == -1) {
                return;
            }
            
            next[index] = node;
        }
    }
}

