package com.hotelhub.command;

public interface ReceptionistCommand {
    void execute();

    void undo();

    String describeCommand();
}
