package com.cdpjenkins;

import akka.actor.typed.ActorRef;
import akka.actor.typed.ActorSystem;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    private static Behavior<String> greeterBehavior() {
        return Behaviors.receive((context, message) -> {
            context.getLog().info("Received: {}", message);
            Thread.sleep(500);
            context.getLog().info("Done processing {}", message);
            return Behaviors.same();
        });
    }

    private static Behavior<Void> rootBehavior() {
        return Behaviors.setup(context -> {

            ActorRef<String> loggerActor = context.spawn(
                    Behaviors.receive((ctx, msg) -> {
                        ctx.getLog().info("LoggerAgent: {}", msg);
                        return Behaviors.same();
                    }),
                    "logger-agent");

            loggerActor.tell("Woohoo!");

            ActorRef<Integer> squareActor = context.spawn(
                    Behaviors.receive((ctx, msg) -> {
                        int square = msg * msg;
                        ctx.getLog().info("{} squared is {}", msg, square);
                        return Behaviors.same();
                    }),
                    "square-agent");

            squareActor.tell(5);
            squareActor.tell(7);
            squareActor.tell(12);

            // Spawn the greeter actor
            ActorRef<String> greeter = context.spawn(greeterBehavior(), "greeter");
            greeter.tell("Hello from Java!");
            greeter.tell("Another message!");
            greeter.tell("etc!");

            // Spawn the HelloWorld actor
            ActorRef<HelloWorld.Greet> helloWorld = context.spawn(HelloWorld.create(), "hello-world");

            // Create a bot to interact with HelloWorld
            ActorRef<HelloWorld.Greeted> bot = context.spawn(
                Behaviors.receive((ctx, msg) -> {
                    ctx.getLog().info("Greeted by {}!", msg.whom());
                    return Behaviors.same();
                }),
                "greeter-bot"
            );





            helloWorld.tell(new HelloWorld.Greet("World", bot));
            helloWorld.tell(new HelloWorld.Greet("Akka", bot));

            logger.info("Done spawning actors");
            return Behaviors.empty();
        });
    }

    public static void main(String[] args) throws InterruptedException {
        logger.info("Starting simple greeter");
        ActorSystem<Void> system = ActorSystem.create(rootBehavior(), "actor-system");

        Thread.sleep(2000);

        logger.info("Shutting down actor system");

        system.terminate();
    }
}

class HelloWorld extends AbstractBehavior<HelloWorld.Greet> {

    public record Greet(String whom, ActorRef<Greeted> replyTo) {}
    public record Greeted(String whom, ActorRef<Greet> from) {}

    public static Behavior<Greet> create() {
        return Behaviors.setup(HelloWorld::new);
    }

    private HelloWorld(ActorContext<Greet> context) {
        super(context);
    }

    @Override
    public Receive<Greet> createReceive() {
        return newReceiveBuilder().onMessage(Greet.class, this::onGreet).build();
    }

    private Behavior<Greet> onGreet(Greet command) {
        getContext().getLog().info("HelloWorld: Hello {}!", command.whom);
        command.replyTo.tell(new Greeted(command.whom, getContext().getSelf()));
        return this;
    }
}

