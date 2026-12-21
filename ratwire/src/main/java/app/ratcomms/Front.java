package app.ratcomms;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Ratwire's start screen: pick the vehicle type. Behind it, two things: pair this phone with a vehicle that's already
 * fitted (Rider), or wire up its boards. The second is behind the setup tools switch, so a rider can't change the
 * wiring by accident. The switch isn't a lock.
 */
final class Front {
    private Front() {}

    private static final String TOOLS = "setup_tools";
    private static String type;
    private static Rider rider;

    static String type() { return type; }

    static boolean boards(MainActivity a) { return a.settings.getBoolean(TOOLS, false); }

    static void close() {
        if (rider != null) rider.close();
        rider = null;
        type = null;
    }

    private static Rider rider(MainActivity a) {
        if (rider == null) rider = new Rider(a);
        return rider;
    }

    static String typeName(String t) {
        for (int i = 0; i < Job.VEHICLES.length; i++) if (Job.VEHICLES[i].equals(t)) return i == 4 ? "Other vehicle" : Job.VEHICLE_NAMES[i];
        return "Vehicle";
    }

    static boolean home(MainActivity a) {
        type = null;
        rider(a).close();
        a.blePages.stopScan();
        a.page.removeAllViews();
        a.title(Product.NAME);
        a.rootPage();
        final boolean tools = boards(a);
        if (!tools && plugged(a)) {
            LinearLayout c = a.card();
            a.text(c, "A board is plugged in", 15, true);
            a.text(c, "Turn on the setup tools to wire it up.", 14, false);
            a.mainButton(c, "Turn on setup tools", v -> turnOn(a, a::home));
        }
        a.text(a.page, "What's your vehicle?", 17, true);
        LinearLayout l = a.list();
        JSONArray all = Vehicles.all(a);
        for (final String t : Job.VEHICLES) {
            int n = 0;
            for (int i = 0; i < all.length(); i++) if (t.equals(all.optJSONObject(i).optString("type"))) n++;
            a.row(l, typeName(t), n > 0 ? n + " paired with this phone" : about(t), v -> vehicle(a, t));
        }
        LinearLayout m = a.list();
        a.row(m, "What the light means", "What the board's status light is telling you", v -> a.lightsPage());
        if (tools) a.row(m, "Connect a board", "Any board, by USB or Bluetooth", v -> a.connectPage("Connect a board", null, a::home));
        a.row(m, "Setup tools: " + (tools ? "on" : "off"), "For whoever wires the vehicle", v -> { if (tools) turnOff(a); else turnOn(a, a::home); });
        return true;
    }

    private static String about(String t) {
        switch (t) {
            case "bike": return "Indicators, lights, horn, starter";
            case "car": return "Lights, accessories, camping gear";
            case "truck": return "Beacons, work lights, air horn, PTO";
            case "trailer": return "Lights that follow the tow vehicle";
            default: return "Start blank and add your own";
        }
    }

    /** One vehicle type: the ones this phone is paired with, pair another, and the boards. */
    static void vehicle(MainActivity a, String t) {
        a.stopLive();
        rider(a).close();
        type = t;
        a.page.removeAllViews();
        a.title(typeName(t));
        a.back(a::home);
        LinearLayout mine = null;
        JSONArray all = Vehicles.all(a);
        for (int i = 0; i < all.length(); i++) {
            final JSONObject x = all.optJSONObject(i);
            if (!t.equals(x.optString("type"))) continue;
            if (mine == null) { a.sub("Paired with this phone"); mine = a.list(); }
            a.row(mine, x.optString("name", "Vehicle"), "Lights, switches and timings", v -> rider(a).open(x));
        }
        LinearLayout l = a.list();
        a.row(l, "Pair this phone", "The boards are fitted and you want to use it", v -> rider(a).scan(t));
        a.row(l, "Set up the boards", "Choose the wiring and put it on the boards", v -> {
            if (boards(a)) connect(a, t); else turnOn(a, () -> connect(a, t));
        });
    }

    private static void connect(MainActivity a, String t) {
        type = t;
        a.connectPage(typeName(t), "Start with the TX: the board your switches are wired to.", () -> vehicle(a, t));
    }

    private static void turnOn(MainActivity a, Runnable then) {
        a.confirm("Turn on the setup tools?", "They change what the starter, brake light and indicators do. Only turn them on if you're wiring the vehicle.", () -> {
            a.settings.edit().putBoolean(TOOLS, true).apply();
            then.run();
        });
    }

    private static void turnOff(MainActivity a) {
        a.settings.edit().putBoolean(TOOLS, false).apply();
        a.home();
    }

    private static boolean plugged(MainActivity a) {
        UsbManager um = (UsbManager) a.getSystemService(Context.USB_SERVICE);
        if (um == null) return false;
        for (UsbDevice d : um.getDeviceList().values()) if (UsbSerial.forDevice(d) != null) return true;
        return false;
    }
}
