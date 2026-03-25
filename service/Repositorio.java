package service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.Branch;
import model.Commit;

public class Repositorio {
    private Map<String, Branch> branches;
    private Branch atual;
    private WorkingDirectory wd;

    public Repositorio(String rootPath) {
        this.branches = new HashMap<String, Branch>();
        this.wd = new WorkingDirectory(rootPath);
    }

    public void commit(String mensagem) {
        Map<String, String> arquivos = wd.readAllFiles();
        ArrayList<Commit> parents = new ArrayList<Commit>();
        parents.add(atual.getCommit());
        Commit novo = new Commit(mensagem, arquivos, parents);
        atual.setHead(novo);
    }

    public void newBranch(String name) {
        Branch newBranch = new Branch(name, atual.getCommit());
        branches.put(name, newBranch);
        atual = newBranch;
    }

    public void checkout(String branch) {
        atual = branches.get(branch);
        wd.writeFiles(atual.getCommit().getContent());
    }

    private Commit findCommonAncestor(Commit current, Commit target) {
        Set<Commit> visitedFromCurrent = new HashSet<>();
        Set<Commit> visitedFromTarget = new HashSet<>();
        Set<Commit> frontierCurrent = new HashSet<>();
        Set<Commit> frontierTarget = new HashSet<>();

        frontierCurrent.add(current);
        frontierTarget.add(target);
        visitedFromCurrent.add(current);
        visitedFromTarget.add(target);

        if (current.equals(target)) {
            return current;
        }

        while (!frontierCurrent.isEmpty() || !frontierTarget.isEmpty()) {
            Set<Commit> nextCurrent = new HashSet<>();
            for (Commit c : frontierCurrent) {
                for (Commit parent : c.getParents()) {
                    if (visitedFromTarget.contains(parent)) {
                        return parent;
                    }
                    if (!visitedFromCurrent.contains(parent)) {
                        visitedFromCurrent.add(parent);
                        nextCurrent.add(parent);
                    }
                }
            }
            frontierCurrent = nextCurrent;

            Set<Commit> nextTarget = new HashSet<>();
            for (Commit c : frontierTarget) {
                for (Commit parent : c.getParents()) {
                    if (visitedFromCurrent.contains(parent)) {
                        return parent;
                    }
                    if (!visitedFromTarget.contains(parent)) {
                        visitedFromTarget.add(parent);
                        nextTarget.add(parent);
                    }
                }
            }
            frontierTarget = nextTarget;
        }
        return null;
    }

    private Map<String, String> mergeFiles(
     Map<String, String> base,
     Map<String, String> current,
     Map<String, String> target) {

        Map<String, String> result = new HashMap<>();

        Set<String> allFiles = new HashSet<>();
        allFiles.addAll(base.keySet());
        allFiles.addAll(current.keySet());
        allFiles.addAll(target.keySet());

        for (String file : allFiles) {

            String baseVal = base.get(file);
            String currentVal = current.get(file);
            String targetVal = target.get(file);

            if (Objects.equals(currentVal, targetVal)) {
                result.put(file, currentVal);
            }
            else if (Objects.equals(currentVal, baseVal)) {
                result.put(file, targetVal);
            }
            else if (Objects.equals(targetVal, baseVal)) {
                result.put(file, currentVal);
            }
            else {
                result.put(file, currentVal);
            }
        }

    return result;
}

    public void merge(String branch, String message) {
        Branch mergingBranch = branches.get(branch);
        Commit ancestor = findCommonAncestor(atual.getCommit(), 
         mergingBranch.getCommit());
        Map<String, String> result = mergeFiles(ancestor.getContent(), 
         atual.getCommit().getContent(),
         mergingBranch.getCommit().getContent());
        ArrayList<Commit> parents = new ArrayList<>();
        parents.add(atual.getCommit());
        parents.add(mergingBranch.getCommit());
        Commit novoCommit = new Commit(message, result, parents);
        atual.setHead(novoCommit);
        wd.writeFiles(result);
    }
}