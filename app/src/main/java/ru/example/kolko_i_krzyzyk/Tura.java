package ru.example.kolko_i_krzyzyk;

public enum Tura {
    X, O;

    public Tura next(){
        return this == X? O: X;
    }
}