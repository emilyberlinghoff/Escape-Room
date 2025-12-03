     * @param engine the game engine
     * @param args   additional command arguments (unused)
     * @return the result message
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

    /**
     * Executes the drop command.
     * 
     * <p>Searches for the specified object in the player's inventory
     * and transfers it to the current location if found.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult indicating success or the reason for failure
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        Player player = engine.getPlayer();
        Location location = engine.getCurrentLocation();

        if (location == null) {
            return CommandResult.ofMessage("You are nowhere. You cannot drop anything.");
        }

        if (objectName == null || objectName.isBlank()) {
            return CommandResult.ofMessage("Drop what?");
        }

        // 1) Try finding by object *name* in inventory
        GameObject obj = player.getInventoryObject(objectName);

        // 2) Try finding by object *id* in inventory
        if (obj == null) {
            for (GameObject candidate : player.getInventory()) {
                if (candidate != null &&
                        objectName.equalsIgnoreCase(candidate.getId())) {
                    obj = candidate;
                    break;
                }
            }
        }

        if (obj == null) {
            return CommandResult.ofMessage("You are not carrying '" + objectName + "'.");
        }

        // Move from inventory to location
        boolean removed = player.removeFromInventory(obj);
        location.addObject(obj);

        String message = "You drop the " + obj.getName() + ".";
        if (!removed) {
            message += " (But something feels off; it still seems to be in your inventory.)";
        }

        return CommandResult.ofMessage(message);
    }
}

