-- CREATION OF THE DATABASE
-- Database creation
--CREATE DATABASE appDB
--    OWNER team
--    ENCODING = 'UTF8';

--CREATE ROLE team
--    LOGIN
--    CREATEROLE
--    CREATEDB
--    REPLICATION
--    ENCRYPTED PASSWORD 'comxchange';

-- CREATION OF SCHEMA TO AVOID NAME CLASHES
-- Drop the comXchange schema, if exists, and any object within it
DROP SCHEMA IF EXISTS comXchange CASCADE;
-- Create the comXchange schema
CREATE SCHEMA comXchange;
COMMENT ON SCHEMA comXchange IS 'Schema for containing the objects of the application';


-- TYPE CREATION
-- for user-table
CREATE TYPE comXchange.COD_PROVINCE AS ENUM(
    'AG','AL','AN','AO','AR','AP','AT','AV','BA','BT','BL','BN','BG','BI','BO','BZ','BS',
    'BR','CA','CL','CB','CI','CE','CT','CZ','CH','CO','CS','CR','KR','CN','EN','FM','FE',
    'FI','FG','FC','FR','GE','GO','GR','IM','IS','SP','AQ','LT','LE','LC','LI','LO','LU',
    'MC','MN','MS','MT','ME','MI','MO','MB','NA','NO','NU','OT','OR','PD','PA','PR','PV',
    'PG','PU','PE','PC','PI','PT','PN','PZ','PO','RG','RA','RC','RE','RI','RN','RM','RO',
    'SA','VS','SS','SV','SI','SR','SO','TA','TE','TR','TO','OG','TP','TN','TV','TS','UD',
    'VA','VE','VB','VC','VR','VV','VI','VT'
);

-- for comic-table
CREATE TYPE comXchange.COMIC_CATEGORY AS ENUM (
    'graphic novel', 'manga', 'comic', 'other'
);
CREATE TYPE comXchange.WEAR_STATE AS ENUM (
    'pristine', 'like new', 'very good', 'good', 'poor'
);
CREATE TYPE comXchange.MEDIA_TYPE AS ENUM (
    'png', 'jpeg'
);

-- DOMAIN CREATION
CREATE DOMAIN comXchange.psw AS VARCHAR(254)
    CONSTRAINT pswcons CHECK (((VALUE)::text ~* '[A-Za-z0-9._%!]{8,}'::text));

CREATE DOMAIN comXchange.email AS VARCHAR(254)
    CONSTRAINT emailcons CHECK (((VALUE)::text ~* '^[A-Za-z0-9._%]+@[A-Za-z0-9.]+[.][A-Za-z]+$'::text));

CREATE DOMAIN comXchange.phone AS VARCHAR(12)
    CONSTRAINT phonecons CHECK (((VALUE)::text ~* '[0-9]{9,}'::text));


-- TABLE CREATION

CREATE TABLE comXchange.appUser
(
    ID SERIAL NOT NULL,
    name VARCHAR(20) NOT NULL,
    surname VARCHAR(25) NOT NULL,
    username VARCHAR(30) UNIQUE NOT NULL,
    psw comXchange.psw NOT NULL,
    province comXchange.COD_PROVINCE NOT NULL,
    city VARCHAR(50) NOT NULL,
    CAP VARCHAR(5) NOT NULL,
    mail comXchange.email NOT NULL,
    phone comXchange.phone,
    coins_counter INTEGER NOT NULL DEFAULT 6,
    penalty_counter INTEGER CHECK (penalty_counter IN (0,1,2,3)) NOT NULL DEFAULT 0,
    photo BYTEA,
    photoMediaType VARCHAR(20),
    PRIMARY KEY(ID)
);


CREATE TABLE comXchange.comic
(
    ID SERIAL NOT NULL,
    ISBN VARCHAR(18),
    title VARCHAR(100) NOT NULL,
    publishing_house VARCHAR(30),
    publishing_year INTEGER NOT NULL,
    collection VARCHAR(30),
    comic_number INTEGER,
    category comXchange.COMIC_CATEGORY NOT NULL,
    score DOUBLE PRECISION CHECK (score BETWEEN 0 AND 5) DEFAULT 0,
    visible BOOLEAN NOT NULL DEFAULT TRUE,
    wear_state comXchange.WEAR_STATE NOT NULL,
    on_loan BOOLEAN NOT NULL DEFAULT FALSE,
    appUser SERIAL NOT NULL,

    PRIMARY KEY(ID),
    FOREIGN KEY(appUser) REFERENCES comXchange.appUser(ID)
    ON DELETE CASCADE
    ON UPDATE CASCADE
);

CREATE TABLE comXchange.comicImage
(
    ID SERIAL NOT NULL,
    photo BYTEA NOT NULL,
    photoMediaType VARCHAR(20) NOT NULL,
    comic SERIAL NOT NULL,

    PRIMARY KEY(ID),
    FOREIGN KEY(comic) REFERENCES comXchange.comic(ID)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE comXchange.negotiation
(
    ID SERIAL NOT NULL,
    sending_time TIMESTAMP WITH TIME ZONE NOT NULL,
    approval_status BOOLEAN,
    comic_delivery BOOLEAN,
    delivery_ack BOOLEAN,
    exchange_completed BOOLEAN CHECK (Exchange_completed IN (NULL,TRUE)),
    comic_review INTEGER CHECK (comic_review BETWEEN 0 AND 5),
    borrower_review INTEGER CHECK (borrower_review BETWEEN 0 AND 5),
    lender_review INTEGER CHECK (lender_review BETWEEN 0 AND 5),
    borrower_penalty BOOLEAN NOT NULL DEFAULT FALSE,
    lender_penalty BOOLEAN NOT NULL DEFAULT FALSE,
    comic SERIAL NOT NULL,
    borrower SERIAL NOT NULL,
    lender SERIAL NOT NULL,

    PRIMARY KEY(ID),
    FOREIGN KEY(comic) REFERENCES comXchange.comic(ID),
    FOREIGN KEY(lender) REFERENCES comXchange.appUser(ID),
    FOREIGN KEY(borrower) REFERENCES comXchange.appUser(ID)
    ON DELETE CASCADE
    ON UPDATE CASCADE
);


CREATE TABLE comXchange.message
(
    ID SERIAL NOT NULL,
    text VARCHAR(300) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    sender SERIAL NOT NULL,
    receiver SERIAL NOT NULL,

    PRIMARY KEY(ID),
    FOREIGN KEY(sender) REFERENCES comXchange.appUser,
    FOREIGN KEY(receiver) REFERENCES comXchange.appUser
    ON DELETE CASCADE
    ON UPDATE CASCADE
);

CREATE TABLE comXchange.saved
(
    appUser SERIAL NOT NULL,
    comic SERIAL NOT NULL,

    PRIMARY KEY (appUser, comic),
    FOREIGN KEY(appUser)REFERENCES comXchange.appUser(ID),
    FOREIGN KEY(comic) REFERENCES comXchange.comic(ID)
    ON DELETE CASCADE
    ON UPDATE CASCADE
);


