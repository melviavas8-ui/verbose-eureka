package daamky.ua.api.command.impl;

import daamky.ua.api.command.Command;
import uwukozhurok.daamky.commands.SecretCodes;

/** Only the command names are advertised; the codes never enter tab completion. */
public final class SecretCodeCommand extends Command {
   public SecretCodeCommand() {
      super("secretcode", "Redeem a secret code", "sc");
   }

   @Override
   public void execute(String label, String[] args) {
      SecretCodes.run(String.join(" ", args));
   }
}
