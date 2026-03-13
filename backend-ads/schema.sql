-- Placements Table
CREATE TABLE placements (
    key TEXT PRIMARY KEY,
    ad_type TEXT NOT NULL, -- BANNER, INTERSTITIAL, NATIVE
    refresh_rate INTEGER DEFAULT 0,
    updated_at INTEGER NOT NULL
);

-- Mediators Table
CREATE TABLE mediators (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    placement_key TEXT NOT NULL,
    mediator_name TEXT NOT NULL, -- admob, unity, applovin
    unit_id TEXT NOT NULL,
    role TEXT NOT NULL, -- PRIMARY, FALLBACK
    priority INTEGER DEFAULT 0,
    is_bidding BOOLEAN DEFAULT FALSE,
    FOREIGN KEY(placement_key) REFERENCES placements(key)
);

-- Initial Data
INSERT INTO placements (key, ad_type, refresh_rate, updated_at) VALUES ('HOME_BANNER', 'BANNER', 30, strftime('%s', 'now'));
INSERT INTO mediators (placement_key, mediator_name, unit_id, role, priority) VALUES ('HOME_BANNER', 'admob', 'ca-app-pub-3940256099942544/6300978111', 'PRIMARY', 1);
INSERT INTO mediators (placement_key, mediator_name, unit_id, role, priority) VALUES ('HOME_BANNER', 'unity', 'Banner_Ads', 'FALLBACK', 2);
