package org.example.cli;

import picocli.CommandLine.Command;
import java.util.concurrent.Callable;

@Command(name = "task",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "Task management CLI")
public class TaskCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        System.out.println("Please specify a command. Use --help for usage.");
        return 0;
    }
}