package afterlight.desktopmodule;

import afterlight.game.Afterlight;
import com.jme3.system.AppSettings;

/**
 * Used to launch a jme application in desktop environment
 *
 */
public class DesktopLauncher {
    public static void main(String[] args) {
        final Afterlight game = new Afterlight();

        final AppSettings appSettings = new AppSettings(true);
        appSettings.setFullscreen(true);

        game.setSettings(appSettings);
        game.setShowSettings(false); //Settings dialog not supported on mac
        game.start();
    }
}
