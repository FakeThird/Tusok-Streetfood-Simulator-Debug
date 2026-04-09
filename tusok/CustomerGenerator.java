package com.github.iskwipi.tusok;

import javafx.application.Platform;
import com.github.iskwipi.tusok.clickety.Customer;
import com.github.iskwipi.tusok.clickety.Order;
import javafx.animation.PauseTransition;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Random;

public class CustomerGenerator {
    private final static int customerTypes = 2;
    private final static double customerY = 137;
    private static double customerX = 5;

    public static void setCustomerX(double x) {
        customerX = x;
    }

    public static void start() {
        PauseTransition delay1 = new PauseTransition(Duration.seconds(1));
        delay1.setOnFinished(e -> Platform.runLater(() -> spawn(new Customer1(5, customerY))));
        delay1.play();

        PauseTransition delay2 = new PauseTransition(Duration.seconds(2));
        delay2.setOnFinished(e -> Platform.runLater(() -> spawn(new Customer2(238, customerY))));
        delay2.play();
    }

    public static void generateCustomer() {
        double queuedX = customerX;
        Random random = new Random();
        PauseTransition delay = new PauseTransition(Duration.seconds(5));
        delay.setOnFinished(e -> Platform.runLater(() -> {
            Customer c = (random.nextInt(customerTypes) == 0) ? 
                         new Customer1(queuedX, customerY) : new Customer2(queuedX, customerY);
            spawn(c);
        }));
        delay.play();
    }

    private static void spawn(Customer customer) {
        var pane = GamePanes.MAIN.getPane();
        Order order = customer.getOrder();

        // 1. Add all nodes to the pane
        pane.getChildren().addAll(
            customer.getShape(),
            order.getShape(),
            order.getPatienceShape(),
            order.getPatienceBackground()
        );
        order.getDetails().forEach(detail -> pane.getChildren().add(detail));

        // 2. LAYER CORRECTLY (Bottom to Top)
        // We do this in runLater to fix the "local2 is null" NPE
        Platform.runLater(() -> {
            if (customer.getShape().getScene() != null) {
                order.getPatienceBackground().toFront();
                order.getPatienceShape().toFront();
                order.getShape().toFront();
                order.getDetails().forEach(d -> d.toFront());
            }
        });
    }
}

class Customer1 extends Customer {
    public Customer1(double originalX, double originalY) {
        super(new Rectangle(135, 161), 
              new ImagePattern(new Image(Tusok.class.getResource("/images/Boy.png").toExternalForm())),
              originalX, originalY,
              new Order(new Rectangle(109, 151), 
                        new ImagePattern(new Image(Tusok.class.getResource("/images/Order.png").toExternalForm())),
                        originalX + 128, originalY - 55, OrderGenerator.generateItems(), 60));
    }
}

class Customer2 extends Customer {
    public Customer2(double originalX, double originalY) {
        super(new Rectangle(135, 161), 
              new ImagePattern(new Image(Tusok.class.getResource("/images/Girl.png").toExternalForm())),
              originalX, originalY,
              new Order(new Rectangle(109, 151), 
                        new ImagePattern(new Image(Tusok.class.getResource("/images/Order.png").toExternalForm())),
                        originalX + 128, originalY - 55, OrderGenerator.generateItems(), 80));
    }
}