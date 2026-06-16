package com.cccstudio.circleit;

import javax.swing.*;

import static java.lang.System.out;

public class Main {

     private static JFrame window;
     private static Location currentLocation = Location.MENU;

     static void main(String[] ignored) {
         window = new JFrame("Circle It");
         window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
         window.setSize(1200,1000);

         window.getContentPane().add(currentLocation.getContent());

         window.setVisible(true);
     }

     public static void changeLocation(Location location) {
         out.println(location);
         currentLocation = location;

         window.getContentPane().removeAll();
         window.getContentPane().add(currentLocation.getContent());

         window.repaint();
         window.revalidate();
     }

}