package com.project.red.buildingblock.application;

public interface CommandHandler<C extends Command, R> {
  R handle(C command);
}
