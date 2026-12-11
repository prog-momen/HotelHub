package com.hotelhub.command;

import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.service.AuditLogService;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class CommandHistory {
    private final Deque<ReceptionistCommand> undoStack = new ArrayDeque<>();
    private final Deque<ReceptionistCommand> redoStack = new ArrayDeque<>();
    private final AuditLogService auditLogService;

    public CommandHistory(AuditLogService auditLogService) {
        this.auditLogService = Objects.requireNonNull(auditLogService, "Audit log service is required.");
    }

    public void executeCommand(ReceptionistCommand command) {
        Objects.requireNonNull(command, "Command is required.");
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        auditLogService.recordEntry("COMMAND_EXECUTE", command.describeCommand());
    }

    public ReceptionistCommand undoLastCommand() {
        if (undoStack.isEmpty()) {
            throw new UndoNotAllowedException("No receptionist actions available to undo.");
        }
        ReceptionistCommand commandToUndo = undoStack.peek();
        try {
            commandToUndo.undo();
        } catch (RuntimeException undoFailure) {
            auditLogService.recordEntry(
                    "COMMAND_UNDO_REFUSED",
                    "Refused undo for [" + commandToUndo.describeCommand() + "]: " + undoFailure.getMessage());
            throw undoFailure;
        }
        undoStack.pop();
        redoStack.push(commandToUndo);
        auditLogService.recordEntry("COMMAND_UNDO", "Undid: " + commandToUndo.describeCommand());
        return commandToUndo;
    }

    public ReceptionistCommand redoLastCommand() {
        if (redoStack.isEmpty()) {
            throw new UndoNotAllowedException("No receptionist actions available to redo.");
        }
        ReceptionistCommand commandToRedo = redoStack.peek();
        commandToRedo.execute();
        redoStack.pop();
        undoStack.push(commandToRedo);
        auditLogService.recordEntry("COMMAND_REDO", "Redid: " + commandToRedo.describeCommand());
        return commandToRedo;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public List<String> listUndoStackDescriptions() {
        List<String> descriptions = new ArrayList<>();
        for (ReceptionistCommand queuedCommand : undoStack) {
            descriptions.add(queuedCommand.describeCommand());
        }
        return Collections.unmodifiableList(descriptions);
    }

    public List<String> listRedoStackDescriptions() {
        List<String> descriptions = new ArrayList<>();
        for (ReceptionistCommand queuedCommand : redoStack) {
            descriptions.add(queuedCommand.describeCommand());
        }
        return Collections.unmodifiableList(descriptions);
    }
}
