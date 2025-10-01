package com.cdpjenkins;

import akka.actor.typed.ActorSystem;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.Behaviors;

public class Main {

    private static Behavior<String> greeterBehavior() {
        return Behaviors.receive((context, message) -> {
            context.getLog().info("Received: {}", message);
            return Behaviors.same();
        });
    }

    public static void main(String[] args) throws InterruptedException {
        ActorSystem<String> system = ActorSystem.create(greeterBehavior(), "simple-greeter");
        system.tell("Hello from Java!");
        system.tell("Another message!");
        system.tell("etc!");

        Thread.sleep(1000);
        system.terminate();
    }
}
