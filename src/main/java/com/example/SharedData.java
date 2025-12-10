package com.example;

public class SharedData {
    public synchronized void pause() throws InterruptedException{
        wait();
    }
    public synchronized void resume(){
        notifyAll();
    }
}