package app.ratcomms;

/**
 * Which product this app is. Everything else is the shared code from ngentil/RATCOMMS (the shared folder);
 * this file and Front take the place of its src/product folder, and must keep the same names.
 */
final class Product {
    private Product() {}

    static final String NAME = "Ratwire";
    static final boolean VEHICLES = true;
    /** Straight to the vehicles; each permission is asked for when it's needed. */
    static final boolean ASK_FIRST = false;
    static final String SHARE = "app.ratwire.share", TAG_MIME = "application/vnd.ratwire.board";
    /** Its own file, so it never overwrites the Ratcomms app's backup. No repo to start with: the person picks one. */
    static final String BACKUP_REPO = "", BACKUP_PATH = "data/ratwire-backup.json", BACKUP_OLD_PATH = null;
}
