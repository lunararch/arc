CREATE DATABASE keycloak;
CREATE DATABASE boardgame_platform;
CREATE DATABASE tictactoe;
CREATE DATABASE showcase;
CREATE DATABASE external_adapter;

GRANT ALL PRIVILEGES ON DATABASE keycloak TO platform;
GRANT ALL PRIVILEGES ON DATABASE boardgame_platform TO platform;
GRANT ALL PRIVILEGES ON DATABASE tictactoe TO platform;
GRANT ALL PRIVILEGES ON DATABASE showcase TO platform;
GRANT ALL PRIVILEGES ON DATABASE external_adapter TO platform;
