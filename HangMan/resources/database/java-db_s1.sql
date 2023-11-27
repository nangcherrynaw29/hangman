
CREATE TABLE Leaderboard(
    player_id varchar constraint  fk_player references  Player,
    game_id varchar constraint  fk_DisplayHangman references  DisplayHangman,
    highscore int constraint fk_scoreboard references  Scoreboard,
    dateTime timestamp not null
);