DROP TABLE IF EXISTS odpoved;
DROP TABLE IF EXISTS vysledok;
DROP TABLE IF EXISTS pridelenie;
DROP TABLE IF EXISTS otazka;
DROP TABLE IF EXISTS test;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS ucitel;


CREATE TABLE ucitel (
ucitelid INT PRIMARY KEY,
meno VARCHAR(100),
priezvisko VARCHAR(100)
);

CREATE TABLE student (
studentid INT PRIMARY KEY,
meno VARCHAR(100),
priezvisko VARCHAR(100),
prihlasovacie_meno VARCHAR(100) UNIQUE
);

CREATE TABLE test (
testid INT PRIMARY KEY,
autor_ucitelid INT,
nazov VARCHAR(255),
FOREIGN KEY (autor_ucitelid)
	REFERENCES ucitel(ucitelid)
	ON DELETE RESTRICT
	ON UPDATE CASCADE
);

CREATE TABLE otazka (
otazkaid INT PRIMARY KEY,
testid INT,
text TEXT,
spravne TEXT,
nespravne1 TEXT,
nespravne2 TEXT,
nespravne3 TEXT,
FOREIGN KEY (testid)
	REFERENCES test(testid)
	ON DELETE CASCADE
	ON UPDATE CASCADE
);

CREATE TABLE pridelenie (
pridelenieid INT PRIMARY KEY,
testid INT,
studentid INT,
ucitelid INT,
cas_pridelenia TIMESTAMP,
FOREIGN KEY (testid)
	REFERENCES test(testid)
	ON DELETE CASCADE
	ON UPDATE CASCADE,
FOREIGN KEY (studentid)
	REFERENCES student(studentid)
	ON DELETE CASCADE
	ON UPDATE CASCADE,
FOREIGN KEY (ucitelid)
	REFERENCES ucitel(ucitelid)
	ON DELETE RESTRICT
	ON UPDATE CASCADE
);

CREATE TABLE vysledok (
vysledokid SERIAL PRIMARY KEY,  --databaza generuje vysledokid ked vlozime novy riadok 
pridelenieid INT,
skore INT,
cas_vypracovania TIMESTAMP,
FOREIGN KEY (pridelenieid)
	REFERENCES pridelenie(pridelenieid)
	ON DELETE CASCADE
	ON UPDATE CASCADE
);

CREATE TABLE odpoved (
vysledokid INT,
otazkaid INT,
text_odpovede TEXT,
PRIMARY KEY (vysledokid, otazkaid),
FOREIGN KEY (vysledokid)
	REFERENCES vysledok(vysledokid)
	ON DELETE CASCADE
	ON UPDATE CASCADE,
FOREIGN KEY (otazkaid)
	REFERENCES otazka(otazkaid)
	ON DELETE CASCADE
	ON UPDATE CASCADE
);

-------------
--INSERTY----
-------------

INSERT INTO ucitel VALUES
(1, 'Jan', 'Novak'),
(2, 'Petra', 'Hruskova'),
(3, 'Martin', 'Kovac');

INSERT INTO student VALUES
(1, 'Anna', 'Mala', 'amala'),
(2, 'Tomas', 'Velky', 'tvelky'),
(3, 'Lucia', 'Novakova', 'lnovakova');

INSERT INTO test VALUES
(1, 1, 'Matematicky test'),
(2, 2, 'Geografia'),
(3, 3, 'Maly testik');

INSERT INTO otazka VALUES
(1, 1, 'Kolko je 2 + 2?', '4', '3', '5', '6'),
(2, 2, 'Hlavne mesto Slovenska?', 'Bratislava', 'Kosice', 'Nitra', 'Presov'),
(3, 1, 'Kolko dni ma tyzden?', '7', '5', '6', '8');

INSERT INTO pridelenie VALUES
(1, 1, 1, 1, '2025-12-01 10:00:00'),
(2, 2, 2, 2, '2025-12-02 11:00:00'),
(3, 3, 3, 3, '2025-12-03 12:00:00');

--vysledok a odpoved vynechane, program bude to doplnit
