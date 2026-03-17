CREATE TABLE usr (
  uid BIGINT PRIMARY KEY AUTO_INCREMENT,
  uname VARCHAR(50) NOT NULL,
  uphone VARCHAR(20) NOT NULL UNIQUE,
  upassword VARCHAR(255) NOT NULL,
  ucreate_time DATETIME NOT NULL,
  last_login DATETIME
);

CREATE TABLE device (
  did VARCHAR(64) PRIMARY KEY,
  uid BIGINT NOT NULL,
  device_name VARCHAR(50) NOT NULL,
  dstatus TINYINT NOT NULL,
  bind_time DATETIME NOT NULL
);

CREATE TABLE care_records (
  rid BIGINT PRIMARY KEY AUTO_INCREMENT,
  uid BIGINT NOT NULL,
  did VARCHAR(64) NOT NULL,
  mode_type VARCHAR(20) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME,
  duration INT NOT NULL,
  rstatus TINYINT NOT NULL
);

CREATE TABLE user_stats (
  stats_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  uid BIGINT NOT NULL,
  total_count INT NOT NULL,
  dry_count INT NOT NULL,
  sterilize_count INT NOT NULL,
  ironing_count INT NOT NULL,
  update_time DATETIME NOT NULL
);

CREATE TABLE consumables (
  cid VARCHAR(64) PRIMARY KEY,
  did VARCHAR(64) NOT NULL,
  filter_life INT NOT NULL,
  fragrance_level INT NOT NULL,
  last_update DATETIME NOT NULL
);
