package app.ratcomms;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** The vehicles this phone is paired with. Each one's secret is sealed with an Android Keystore key. */
final class Vehicles {
    private Vehicles() {}

    private static final String ALIAS = "ratwire-rider";

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("vehicles", Context.MODE_PRIVATE); }

    static JSONArray all(Context c) {
        try { return new JSONArray(prefs(c).getString("list", "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    static void add(Context c, String node, String type, String name, String pid, String secretHex) throws Exception {
        JSONArray out = without(c, node);
        out.put(new JSONObject().put("node", node).put("type", type).put("name", name).put("pid", pid).put("secret", seal(secretHex)));
        prefs(c).edit().putString("list", out.toString()).apply();
    }

    static void remove(Context c, String node) { prefs(c).edit().putString("list", without(c, node).toString()).apply(); }

    private static JSONArray without(Context c, String node) {
        JSONArray a = all(c), out = new JSONArray();
        for (int i = 0; i < a.length(); i++) if (!node.equals(a.optJSONObject(i).optString("node"))) out.put(a.opt(i));
        return out;
    }

    static byte[] secret(JSONObject v) throws Exception { return Node.hex(open(v.getString("secret"))); }

    private static SecretKey key() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(ALIAS)) return ((KeyStore.SecretKeyEntry) ks.getEntry(ALIAS, null)).getSecretKey();
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build());
        return kg.generateKey();
    }

    private static String seal(String plain) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key());
        byte[] iv = c.getIV(), ct = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] all = new byte[iv.length + ct.length];
        System.arraycopy(iv, 0, all, 0, iv.length);
        System.arraycopy(ct, 0, all, iv.length, ct.length);
        return Base64.encodeToString(all, Base64.NO_WRAP);
    }

    private static String open(String sealed) throws Exception {
        byte[] all = Base64.decode(sealed, Base64.NO_WRAP);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, all, 0, 12));
        return new String(c.doFinal(all, 12, all.length - 12), StandardCharsets.UTF_8);
    }
}
