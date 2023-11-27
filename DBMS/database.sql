CREATE TABLE Player (
                        player_id varchar
                            constraint pk_player
                                PRIMARY KEY ,
                        game_id varchar
                            constraint fk_player
                                references DisplayHangman,
                        name VARCHAR(20) NOT NULL,
                        nickname VARCHAR(20) NOT NULL,
                        points numeric constraint fk_Scoreband references Scoreboard);

CREATE TABLE Scoreboard ( points numeric
                              constraint pk_scoreboard  primary key ,
                          tries numeric constraint pk_Scoreboard primary key ,
                          highscore numeric);

CREATE TABLE DisplayHangman (
                                game_id varchar
                                    CONSTRAINT pk_displayhangman
                                        PRIMARY KEY,
                                wordHide CHAR,
                                wordGuess CHAR,
                                tree VARCHAR(255),
                                correctLetter CHAR,
                                incorrectLetter CHAR,
                                tries numeric ,
                                points numeric constraint fk_scoreboard  references  Scoreboard,
                                level numeric constraint fk_difficulty references  difficulty
);


Create table difficulty (
                            level_1 char(4),
                            level_2 char(6),
                            level_3 char(8),
                            level_4 char(10));
insert into difficulty(level_1)
values ('kite'),
       ('drum'),
       ('frog'),
       ('leap'),
       ('plum'),
       ('lamp'),
       ('milk'),
       ('road'),
       ('jump'),
       ('myth');
insert into difficulty(level_2)
values ('autumn'),
       ('cipher'),
       ('splint'),
       ('mystic'),
       ('jigsaw'),
       ('huddle'),
       ('juggle'),
       ('divine'),
       ('allure'),
       ('vortex');

insert into difficulty(level_3)
values ('treasure'),
       ('language'),
       ('rehearse'),
       ('favorite'),
       ('delicate'),
       ('consider'),
       ('festival'),
       ('peaceful'),
       ('patience'),
       ('industry');
insert into difficulty(level_4)
values ('revolution'),
       ('literature'),
       ('legitimate'),
       ('phenomenal'),
       ('inquisitor'),
       ('eaglewoods'),
       ('habitation'),
       ('pacemakers'),
       ('validation'),
       ('wardenship');


create table Backlog(
                        length numeric
                            constraint pk_Backlog PRIMARY KEY ,
                        incorrectLetter char,
                        correctLetter char,
                        points numeric constraint  fk_scoreboard references  Scoreboard,
                        level numeric constraint fk_difficulty references  difficulty
);

create table Leaderboard(
                            player_id varchar constraint  fk_player references  Player,
                            game_id varchar constraint  fk_DisplayHangman references  DisplayHangman,
                            highscore int constraint fk_scoreboard references  Scoreboard,
                            dateTime timestamp not null
);