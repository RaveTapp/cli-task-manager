package org.example.cli;

import org.example.TaskRepository;
import picocli.CommandLine;

public class CliUtil {

    public static void registerSubcommands(CommandLine commandLine, TaskRepository taskRepository) {
        commandLine.addSubcommand("add", new org.example.cli.TaskAddCommand(taskRepository));
        commandLine.addSubcommand("list", new org.example.cli.TaskListCommand(taskRepository));
        commandLine.addSubcommand("start", new org.example.cli.TaskStartCommand(taskRepository));
        commandLine.addSubcommand("done", new org.example.cli.TaskDoneCommand(taskRepository));
        commandLine.addSubcommand("delete", new org.example.cli.TaskDeleteCommand(taskRepository));
    }
}
