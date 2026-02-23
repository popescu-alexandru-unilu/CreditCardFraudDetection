--Credit card fraud system - db schema
--create unique Ids automatically for each table
 CREATE  SEQUENCE transactions
 START WITH 1
 INCREMENT BY 1
 NOCACHE
 NOCYCLE;

 CREATE SEQUENCE seq_transaction_records
 START WITH 1
 INCREMENT BY 1
 NOCACHE
 NOCYCLE;

 CREATE SEQUENCE seq_activation_rules
 START WITH 1
 INCREMENT BY 1
 NOCACHE
 NOCYCLE;

 CREATE SEQUENCE seq_card_collection
 START WITH 1
 INCREMENT BY 1
 NOCACHE
 NOCYCLE;

 --main tables;
 --Transfers(Transactions) table  : we store every transaction attempt made with a credit card  
 CREATE TABLE transfers(
ID NUMBER(21) PRIMARY KEY,
EXTERNAL_REF VARCHAR2(90) unique,-- external system reference
CARD_TOKEN VARCHAR2(90) NOT NULL,-- for security
AMOUNT NUMBER(21,4) NOT NULL,--transaction amount
CURRENCY CHAR(3) NOT NULL,--currency(usd,eur...)

VENDOR_ID VARCHAR(284) NOT NULL,--merchant who processed this
VENDOR_COUNTRY VARCHAR2(2) NOT NULL,--the country

CUSTOMER_ID VARCHAR(84) NOT NULL,
IP_ADDRESS VARCHAR(49) NOT NULL,

TRANSFER_TIME TIMESTAMP NOT NULL,-- when transaction happened
CREATED_AT TIMESTAMP NOT NULL   --when we record it in our system
 );

 -- record table: we store the fraud detection decision for each transfer one record per transaction
 
 CREATE TABLE transaction_records(
ID NUMBER(21) PRIMARY KEY,
TRANSFER_ID NUMBER(21) NOT NULL unique,--links to the transfer id (1 to 1 relationship)

RISK_SCORE NUMBER(6) NOT NULL,
APPROVAL VARCHAR2(12) NOT NULL, --final decision(approve,review,or block)
PROCESSED_AT TIMESTAMP NOT NULL,--when we made the decision
CONSTRAINT FK_RECORD_TRANSACTION
FOREIGN KEY (TRANSFER_ID)
REFERENCES transfers(ID),
CONSTRAINT CK_RESULT_APPROVAL
CHECK (APPROVAL IN ('APPROVE', 'REVIEW', 'BLOCK'))

 );
 --we store which fraud detection rules were triggered for each result;multiple rules can trigger for one transaction
 CREATE TABLE activation_rules(
ID NUMBER(21) PRIMARY KEY,
RECORD_ID NUMBER(21) NOT NULL ,

RULE_CODE VARCHAR2(68) NOT NULL,
DESCRIPTION VARCHAR2(257),
POINTS NUMBER(6) NOT NULL,
CONSTRAINT FK_ACTIVATION_RESULT
FOREIGN KEY (RECORD_ID)
REFERENCES transaction_records(ID)
 );

 CREATE TABLE card_collection(
ID NUMBER(21) PRIMARY KEY,
CARD_TOKEN VARCHAR2(84) NOT NULL ,
COLLECTION_TYPE VARCHAR2(12) NOT NULL,
ACTIVE NUMBER(1) DEFAULT 1 NOT NULL,
REASON VARCHAR2(257) NOT NULL,
CREATED_AT TIMESTAMP NOT NULL,

CONSTRAINT CK_COLLECTION_TYPE
CHECK (COLLECTION_TYPE IN ('BLACKLIST', 'WHITELIST')),
CONSTRAINT CK_COLLECTION_TYPE_ACTIVE
CHECK (ACTIVE IN (0,1))
 );

 CREATE TABLE transfer_labels(
  TRANSFER_ID NUMBER(21) PRIMARY KEY,
  IS_FRAUD NUMBER(1) NOT NULL CHECK (IS_FRAUD IN (0,1)),
  CONSTRAINT FK_LABELTRANSFER FOREIGN KEY (TRANSFER_ID)REFERENCES transfers(ID)
 );

 

