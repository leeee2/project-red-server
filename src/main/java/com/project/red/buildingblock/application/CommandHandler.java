package com.project.red.buildingblock.application;

public interface CommandHandler<C extends Command, R extends Result> {
  R handle(C command);
}
