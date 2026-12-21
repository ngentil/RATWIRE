package app.ratcomms;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.os.Build;
import android.os.ParcelUuid;
import android.os.SystemClock;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The rider's side (was the Ratwire Ride app): pair this phone while the vehicle's pairing sequence has pairing open,
 * see its lights and switches, change timings, and hand it over. The board only allows a paired phone those things,
 * whatever the setup tools switch says.
 */
@SuppressLint("MissingPermission")
final class Rider {
    private final MainActivity a;
    private BleLink link;
    private volatile RideSession ride;
    private JSONObject me;          // the connected vehicle's record
    private BluetoothLeScanner scanner;
    private ScanCallback scanCb;
    private int turn;               // goes up when the rider moves on: a slower answer from before is dropped

    Rider(MainActivity a) { this.a = a; }

    /** Lets go of the vehicle and stops looking. */
    void close() {
        turn++;
        stopScan();
        ride = null;
        me = null;
        BleLink l = link;
        link = null;
        if (l != null) { l.gone = null; new Thread(l::close).start(); }
    }

    // ---------- looking ----------

    private interface Found { void at(BluetoothDevice d, String node, String side); }

    private void stopScan() {
        try { if (scanner != null && scanCb != null) scanner.stopScan(scanCb); } catch (Exception ignored) {}
        scanner = null;
        scanCb = null;
    }

    /** Listens for boards that are set up (not new ones). Each board once. `over` runs after 30 s of looking. */
    private void look(TextView say, Found f, Runnable over) {
        BluetoothManager bm = (BluetoothManager) a.getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter ad = bm == null ? null : bm.getAdapter();
        if (ad == null || !ad.isEnabled()) { say.setText("Turn Bluetooth on, then try again."); return; }
        if (Build.VERSION.SDK_INT < 31 && !BlePages.locationOn(a)) { say.setText("Turn on Location on this phone, then try again. This version of Android needs it to look for Bluetooth."); return; }
        long wait = Math.max(0, ScanGate.waitMs(SystemClock.elapsedRealtime()));
        final int my = turn;
        a.ui.postDelayed(() -> {
            if (my != turn) return;
            scanner = ad.getBluetoothLeScanner();
            if (scanner == null) { say.setText("Turn Bluetooth on, then try again."); return; }
            final Set<String> seen = new HashSet<>();
            scanCb = new ScanCallback() {
                @Override public void onScanResult(int t, ScanResult r) {
                    a.runOnUiThread(() -> {
                        if (my != turn || r.getScanRecord() == null) return;
                        byte[] md = r.getScanRecord().getManufacturerSpecificData(0xFFFF);
                        if (md == null || md.length < 5 || md[0] == 0) return;
                        String node = Node.toHex(Arrays.copyOfRange(md, 1, 5)), n = r.getScanRecord().getDeviceName();
                        if (n == null || !seen.add(node)) return;   // the name comes a moment later: wait for it
                        f.at(r.getDevice(), node, n.endsWith("-RX") ? "rx" : n.endsWith("-TX") ? "tx" : "");
                    });
                }
                @Override public void onScanFailed(int code) {
                    a.runOnUiThread(() -> { if (my == turn) say.setText("Android couldn't start looking (error " + code + "). Turn Bluetooth off and on, then try again."); });
                }
            };
            ScanGate.started(SystemClock.elapsedRealtime());
            try {
                scanner.startScan(Collections.singletonList(new ScanFilter.Builder().setServiceUuid(new ParcelUuid(BleLink.SVC)).build()),
                        new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), scanCb);
            } catch (Exception e) { say.setText("Couldn't look: " + e.getMessage()); return; }
            a.ui.postDelayed(() -> { if (my == turn) { stopScan(); over.run(); } }, 30000);
        }, wait);
    }

    /** Off the screen thread; the answer is dropped if the rider has moved on. */
    private interface Work<T> { T run() throws Exception; }
    private interface Then<T> { void got(T t); }

    private <T> void bg(Work<T> w, Then<T> then, Then<String> bad) {
        final int my = turn;
        a.bg.execute(() -> {
            T r = null;
            String err = null;
            try { r = w.run(); } catch (Exception e) { err = e.getMessage() == null ? "Something went wrong." : e.getMessage(); }
            final T fr = r;
            final String fe = err;
            a.runOnUiThread(() -> {
                if (my != turn) return;
                if (fe != null) bad.got(fe); else then.got(fr);
            });
        });
    }

    private void wait(String title, String what, Runnable cancel) {
        a.progressPage(title, what);
        a.back("Cancel", cancel);
    }

    /** Connects and starts a sealed session. Off the screen thread. */
    private JSONObject connect(BluetoothDevice d, int my) throws Exception {
        BleLink l = new BleLink();
        l.connect(a, d);
        RideSession s = new RideSession(l);
        try {
            JSONObject h = s.hello();
            synchronized (this) {
                if (my != turn) throw new Exception("Cancelled");
                link = l;
                ride = s;
            }
            l.gone = () -> a.runOnUiThread(() -> { if (link == l) { a.home(); a.toastPage("The vehicle disconnected."); } });
            return h;
        } catch (Exception e) { l.close(); throw e; }
    }

    // ---------- pairing ----------

    void scan(String type) { a.withPerms(BlePages.perms(), () -> scanPage(type)); }

    private void scanPage(String type) {
        close();
        a.stopLive();
        a.page.removeAllViews();
        a.title("Pair this phone");
        a.back(() -> Front.vehicle(a, type));
        LinearLayout how = a.card();
        a.text(how, "1.  Switch the vehicle on.\n2.  Tap its output board below.\n3.  Do the pairing sequence on its switches.", 15, false);
        a.text(how, "The output board (RX) has the lights and timings. Pair the input board (TX) as well if you want to see its switches.", 13, false).setTextColor(Cine.DIM);
        final LinearLayout list = a.list();
        list.setVisibility(android.view.View.GONE);
        final TextView say = a.text(a.page, "Looking… this can take up to 30 seconds.", 14, false);
        say.setTextColor(Cine.DIM);
        look(say, (d, node, side) -> {
            list.setVisibility(android.view.View.VISIBLE);
            a.row(list, (side.equals("rx") ? "Output board " : side.equals("tx") ? "Input board " : "Board ") + node.substring(2).toUpperCase(java.util.Locale.ROOT),
                    side.equals("rx") ? "Lights and timings" : side.equals("tx") ? "Switches" : "Tap to connect", v -> meet(d, type, side));
        }, () -> say.setText("Finished looking. Not here? Switch the vehicle off and on, then go back and try again: its Bluetooth opens for 10 minutes."));
    }

    private void meet(BluetoothDevice d, String type, String side) {
        stopScan();
        final int my = ++turn;
        wait("Pair this phone", "Connecting… this can take up to 25 seconds.", () -> Front.vehicle(a, type));
        bg(() -> connect(d, my), h -> {
            if (h.has("vehicle") && !h.optBoolean("vehicle")) {
                Front.vehicle(a, type);
                a.toastPage("That board isn't on a vehicle.");
                return;
            }
            pairPage(h, type, side, "");
        }, e -> { Front.vehicle(a, type); a.toastPage(e); });
    }

    private void pairPage(JSONObject h, String type, String side, String typed) {
        a.page.removeAllViews();
        a.title("Pair this phone");
        a.back("Cancel", () -> Front.vehicle(a, type));
        LinearLayout c = a.card();
        a.text(c, "Do the pairing sequence on the vehicle now, then tap Pair.", 16, true);
        a.text(c, "Its light turns red, blue and green in turn while pairing is open. Whoever wired it can give you the sequence.", 13, false).setTextColor(Cine.DIM);
        String first = !typed.isEmpty() ? typed : !h.optString("name").isEmpty() ? h.optString("name") : "My " + Front.typeName(type).toLowerCase(java.util.Locale.ROOT);
        a.text(c, "Name", 13, true);
        final EditText name = a.edit(c, first, "Name for this vehicle");
        a.mainButton(a.page, "Pair", v -> {
            final String nm = name.getText().toString().trim().isEmpty() ? first : name.getText().toString().trim();
            wait("Pair this phone", "Pairing…", () -> Front.vehicle(a, type));
            bg(() -> ride.send(new JSONObject().put("cmd", "ride_pair").put("name", Build.MODEL)), r -> {
                if (!r.optBoolean("ok")) {
                    pairPage(h, type, side, nm);
                    a.toastPage(plain(r.optString("error")));
                    return;
                }
                try { Vehicles.add(a, h.optString("node"), type, nm, r.getString("pid"), r.getString("secret")); }
                catch (Exception e) { a.home(); a.failed("Paired, but this phone couldn't save it: " + e.getMessage()); return; }
                me = find(h.optString("node"));
                load();
                a.moment("PAIRED", nm);
            }, e -> { Front.vehicle(a, type); a.toastPage(e); });
        });
    }

    /** The board's answers in the app's words. */
    static String plain(String e) {
        if (e.startsWith("pairing isn't open")) return "Pairing isn't open yet. Do the pairing sequence on the vehicle first.";
        if (e.startsWith("5 phones")) return "5 phones are paired already. Do the clear phones sequence on the vehicle first.";
        return e.isEmpty() ? "The vehicle said no." : e;
    }

    private JSONObject find(String node) {
        JSONArray all = Vehicles.all(a);
        for (int i = 0; i < all.length(); i++) if (node.equals(all.optJSONObject(i).optString("node"))) return all.optJSONObject(i);
        return null;
    }

    // ---------- a paired vehicle ----------

    void open(JSONObject v) { a.withPerms(BlePages.perms(), () -> openPage(v)); }

    private void openPage(JSONObject v) {
        close();
        a.stopLive();
        final String type = v.optString("type"), node = v.optString("node");
        a.page.removeAllViews();
        a.title(v.optString("name", "Vehicle"));
        a.back(() -> Front.vehicle(a, type));
        final TextView say = a.text(a.page, "Looking for it nearby. Switch the vehicle on.", 15, false);
        LinearLayout l = a.list();
        a.row(l, "Forget on this phone", "The vehicle still lists this phone until its phones are cleared", x -> a.confirm("Forget " + v.optString("name") + "?",
                "You'll need the pairing sequence to pair again.", () -> { Vehicles.remove(a, node); Front.vehicle(a, type); }));
        look(say, (d, n, side) -> {
            if (!n.equalsIgnoreCase(node)) return;
            stopScan();
            final int my = ++turn;
            wait(v.optString("name", "Vehicle"), "Connecting…", () -> Front.vehicle(a, type));
            bg(() -> {
                connect(d, my);
                JSONObject r = ride.login(v.getString("pid"), Vehicles.secret(v));
                if (!r.optBoolean("ok")) throw new Exception("This phone isn't paired with it any more. Pair it again.");
                return r;
            }, r -> { me = v; load(); }, e -> { Front.vehicle(a, type); a.toastPage(e); });
        }, () -> say.setText("Couldn't find it. Move closer and check the vehicle is on, then go back and try again."));
    }

    private void lost(String e) { a.home(); a.toastPage(e); }

    private void load() {
        wait(me.optString("name"), "Reading the vehicle…", a::home);
        bg(() -> new JSONObject[]{cmd("info"), cmd("status"), cmd("ride_phones")}, r -> new VehiclePage(r[0], r[1], r[2]).show(), this::lost);
    }

    private JSONObject cmd(String c) throws Exception { return ride.send(new JSONObject().put("cmd", c)); }

    static String name(JSONObject cfg, String key, int ch, String kind) {
        JSONArray l = cfg == null ? null : cfg.optJSONArray(key);
        for (int i = 0; l != null && i < l.length(); i++) {
            JSONObject x = l.optJSONObject(i);
            if (x.optInt("ch") == ch && !x.optString("name").isEmpty()) return x.optString("name");
        }
        return kind + " " + ch;
    }

    /** The connected vehicle: its lights and switches, live, then timings, phones and handing over. */
    private final class VehiclePage extends LivePage {
        private final JSONObject cfg, ph;
        private volatile JSONObject st;
        private volatile String err;
        private JSONObject drawn;
        private final List<TextView> outs = new ArrayList<>(), ins = new ArrayList<>();
        private TextView quiet;

        VehiclePage(JSONObject info, JSONObject st, JSONObject ph) {
            super(Rider.this.a);
            this.cfg = info.optJSONObject("config");
            this.st = st;
            this.ph = ph;
        }

        private void group(String title, String key, String kind, String on, List<TextView> to) {
            JSONArray l = st.optJSONArray(key);
            if (l == null || l.length() == 0) return;
            LinearLayout c = a.card();
            a.text(c, title, 15, true);
            for (int i = 0; i < l.length(); i++) to.add(a.pair(c, name(cfg, key, l.optJSONObject(i).optInt("ch"), kind), ""));
        }

        private void draw() {
            JSONObject s = st;
            if (s == drawn) return;
            drawn = s;
            fill(s.optJSONArray("outputs"), "on", outs);
            fill(s.optJSONArray("inputs"), "active", ins);
            quiet.setVisibility(s.optBoolean("fault") ? android.view.View.VISIBLE : android.view.View.GONE);
        }

        private void fill(JSONArray l, String key, List<TextView> t) {
            for (int i = 0; l != null && i < l.length() && i < t.size(); i++) {
                boolean on = l.optJSONObject(i).optBoolean(key);
                t.get(i).setText(on ? "On" : "Off");
                t.get(i).setTextColor(on ? 0xFF7FD08A : Cine.DIM);
            }
        }

        @Override void build() {
            a.title(me.optString("name", "Vehicle"));
            a.back("Disconnect", a::home);
            quiet = a.text(a.page, "A partner board has gone quiet.", 15, true);
            quiet.setTextColor(MainActivity.AMBER_TEXT);
            group("Lights and outputs", "outputs", "Output", "on", outs);
            group("Switches", "inputs", "Input", "active", ins);
            LinearLayout l = a.list();
            if (!outs.isEmpty()) a.row(l, "Timings", "Indicators, brake flashes, heaters", v -> timings(cfg));
            JSONArray p = ph.optJSONArray("phones");
            int n = p == null ? 0 : p.length();
            a.row(l, "Paired phones", n + " of 5", v -> phones(p));
            a.row(l, "What the light means", "What the board's status light is telling you", v -> lights());
            a.row(l, "Hand over to a new owner", "Takes this phone off and lets theirs pair", v -> a.confirm("Hand over this vehicle?",
                    "This phone is removed from it, and pairing opens for 3 minutes so the new owner can pair theirs. Do it with them at the vehicle.", Rider.this::handOver));
            draw();
            work(() -> {
                while (running) {
                    for (int i = 0; i < 20 && running; i++) sleep(50);
                    RideSession s = ride;
                    if (!running || s == null) return;
                    try { st = s.send(new JSONObject().put("cmd", "status")); }
                    catch (Exception e) { if (running) err = String.valueOf(e.getMessage()); return; }
                }
            });
            every(250, () -> { if (err != null) { String e = err; err = null; lost(e); } else draw(); });
        }

        private void phones(JSONArray p) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; p != null && i < p.length(); i++)
                s.append(i > 0 ? "\n" : "").append(p.optString(i)).append(p.optString(i).equals(ph.optString("me")) ? " (this phone)" : "");
            new android.app.AlertDialog.Builder(a).setTitle("Paired phones").setMessage(s + "\n\nThe clear phones sequence on the vehicle removes them all.")
                    .setPositiveButton("OK", null).show();
        }
    }

    private void lights() {
        a.stopLive();
        a.page.removeAllViews();
        a.title("What the light means");
        a.back(this::load);
        Lights.fill(a.card(), Cine.TEXT, Cine.DIM);
    }

    private void handOver() {
        final String node = me.optString("node");
        a.stopLive();
        wait(me.optString("name"), "Handing over…", a::home);
        bg(() -> cmd("ride_transfer"), r -> {
            if (!r.optBoolean("ok")) { load(); a.toastPage(plain(r.optString("error"))); return; }
            Vehicles.remove(a, node);
            a.home();
            a.toastPage("Done. The new owner has 3 minutes: open Ratwire on their phone, pick the vehicle type, then Pair this phone.");
        }, this::lost);
    }

    // ---------- timings ----------

    private static final Map<String, String> WORDS = new LinkedHashMap<>();
    static {
        WORDS.put("pulse", "on for a set time");
        WORDS.put("toggle", "press on, press off");
        WORDS.put("follow", "on while the switch is on");
        WORDS.put("flash", "flashes");
        WORDS.put("flash_hold", "flashes while held");
        WORDS.put("brake", "quick flashes, then on");
        WORDS.put("level", "steps through levels");
        WORDS.put("delay_off", "stays on a while after");
    }

    private void timings(JSONObject cfg) {
        a.stopLive();
        wait("Timings", "Reading timings…", a::home);
        bg(() -> cmd("ride_rules"), r -> {
            if (!r.optBoolean("ok")) { load(); a.toastPage(plain(r.optString("error"))); return; }
            timingsPage(cfg, r.optJSONArray("rules"));
        }, this::lost);
    }

    /** One card per rule with a timing a rider may change. Which switch works what can't be changed here. */
    private void timingsPage(JSONObject cfg, JSONArray rules) {
        a.page.removeAllViews();
        a.title("Timings");
        a.back(this::load);
        a.text(a.page, "Which switch works what stays as it was wired.", 14, false).setTextColor(Cine.DIM);
        int shown = 0;
        for (int k = 0; rules != null && k < rules.length(); k++) {
            final JSONObject m = rules.optJSONObject(k);
            String mode = m.optString("mode");
            final boolean flashy = mode.equals("flash") || mode.equals("flash_hold") || mode.equals("brake");
            boolean timed = mode.equals("pulse") || mode.equals("delay_off"), presses = m.has("presses");
            boolean count = mode.equals("brake") || mode.equals("level");
            if (!flashy && !timed && !count && !presses) continue;
            shown++;
            LinearLayout c = a.card();
            a.text(c, name(cfg, "outputs", m.optInt("out"), "Output"), 16, true);
            String w = WORDS.get(mode);
            a.text(c, w == null ? mode : w.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + w.substring(1), 13, false).setTextColor(Cine.DIM);
            final EditText ms = flashy || timed ? field(c, flashy ? "Seconds on, then the same off (0.04 to 1.5)" : "Seconds on", m.optInt("ms") / 1000.0) : null;
            final EditText cancel = mode.equals("flash") ? field(c, "Stops by itself after (seconds, 0 = never)", m.optInt("cancel_ms") / 1000.0) : null;
            final EditText cnt = count ? field(c, mode.equals("brake") ? "Quick flashes (1 to 10)" : "Levels (1 to 10)", m.optInt("count")) : null;
            final EditText pr = presses ? field(c, "Presses (2 to 9)", m.optInt("presses")) : null;
            a.button(c, "Save", v -> {
                final JSONObject t = new JSONObject();
                try {
                    t.put("cmd", "ride_tune").put("i", m.getInt("i"));
                    if (ms != null) t.put("ms", Math.round(num(ms) * 1000));
                    if (cancel != null) t.put("cancel_ms", Math.round(num(cancel) * 1000));
                    if (cnt != null) t.put("count", (int) num(cnt));
                    if (pr != null) t.put("presses", (int) num(pr));
                } catch (Exception e) { a.toastPage("Check the numbers."); return; }
                wait("Timings", "Saving…", a::home);
                bg(() -> new JSONObject[]{ride.send(t), cmd("ride_rules")}, r -> {
                    timingsPage(cfg, r[1].optJSONArray("rules"));
                    a.toastPage(r[0].optBoolean("ok") ? "Saved." : plain(r[0].optString("error")));
                }, this::lost);
            });
        }
        if (shown == 0) a.text(a.page, "Nothing on this board has a timing to change.", 15, false);
    }

    private static double num(EditText e) { return Double.parseDouble(e.getText().toString().trim()); }

    private EditText field(LinearLayout c, String label, double v) {
        a.text(c, label, 13, false);
        EditText e = a.edit(c, v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 1000) / 1000.0), label);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return e;
    }
}
