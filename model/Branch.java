package model;
public class Branch {
    private String nome;
    private Commit head;

    public Branch(String name, Commit head) {
        this.nome = name;
        this.head = head;
    }

    public void setHead(Commit newHead) {
        this.head = newHead;
    }

    public Commit getCommit(){return head;}
}