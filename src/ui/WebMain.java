package ui;

import web.BankingHttpServer;

public class WebMain {
    public static void main(String[] args) {
        try {
            new BankingHttpServer().start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

