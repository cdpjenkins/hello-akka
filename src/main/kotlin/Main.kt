import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.javadsl.Behaviors

fun greeterBehavior(): Behavior<String> {
    return Behaviors.receive { context, message ->
        context.log.info("Received: $message")
        Behaviors.same()
    }
}

fun main() {
    val system = ActorSystem.create(greeterBehavior(), "simple-greeter")
    system.tell("Hello from Kotlin!")
    system.tell("Another message!")
    system.tell("etc!")

    Thread.sleep(1000)
    system.terminate()
}
