package model;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Commit {
    private static int newid = 1000;
    private int id;
    private String message;
    private List<Commit> parents;
    private Map<String, String> files;

    public Commit(String message, Map<String, String> files, List<Commit> parents) {
        this.id = newid++;
        this.message = message;
        this.parents = parents;
        this.files = new HashMap<>(files);
    }

    public Set<Commit> getParents() {
        HashSet<Commit> parentsSet = new HashSet<Commit>();
        for (Commit element : parents) {
            parentsSet.add(element);
        }
        return parentsSet;
    }

    public Map<String, String> getContent() {return new HashMap<>(files);}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Commit)) return false;
        Commit other = (Commit) o;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}