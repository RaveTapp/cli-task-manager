package org.example;

import org.example.cli.TaskCommand;
import picocli.CommandLine;

import java.nio.file.Path;

import static org.example.cli.CliUtil.registerSubcommands;

public class App {
    static void main(String[] args) {
        Path filePath = Path.of("Tasks.json");
        TaskRepository taskRepository = new FileTaskRepository(filePath);

        TaskCommand taskCommand = new TaskCommand();

        CommandLine commandLine = new CommandLine(taskCommand).setExecutionStrategy(new CommandLine.RunLast());

        registerSubcommands(commandLine, taskRepository);

        int exitCode = 1;

        try {
            exitCode = commandLine.execute(args);
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }

        System.exit(exitCode);
    }
}
