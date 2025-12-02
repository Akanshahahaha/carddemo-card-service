
CREATE TABLE cards (
    card_number VARCHAR(16) PRIMARY KEY,
    
    account_id BIGINT NOT NULL,
    
    customer_id BIGINT NOT NULL,
    
    cvv_code VARCHAR(3) NOT NULL,
    
    embossed_name VARCHAR(50) NOT NULL,
    
    expiration_date DATE NOT NULL,
    
    active_status CHAR(1) NOT NULL DEFAULT 'Y',
    
    card_type VARCHAR(20) NOT NULL DEFAULT 'CREDIT',
    issue_date DATE NOT NULL,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX idx_cards_account ON cards(account_id);
CREATE INDEX idx_cards_customer ON cards(customer_id);
CREATE INDEX idx_cards_status ON cards(active_status);
CREATE INDEX idx_cards_expiration ON cards(expiration_date);
CREATE INDEX idx_cards_type ON cards(card_type);
CREATE INDEX idx_cards_issue_date ON cards(issue_date);

ALTER TABLE cards ADD CONSTRAINT chk_active_status 
    CHECK (active_status IN ('Y', 'N', 'B', 'E'));

ALTER TABLE cards ADD CONSTRAINT chk_cvv_code 
    CHECK (cvv_code ~ '^[0-9]{3}$');

ALTER TABLE cards ADD CONSTRAINT chk_card_number 
    CHECK (card_number ~ '^[0-9]{16}$');

ALTER TABLE cards ADD CONSTRAINT chk_dates 
    CHECK (expiration_date > issue_date);

COMMENT ON TABLE cards IS 'Card master data migrated from mainframe CARDDAT VSAM file and CARDXREF';
COMMENT ON COLUMN cards.card_number IS 'Card number from CARD-NUM (PIC 9(16)) - 16 digits, validated with Luhn algorithm';
COMMENT ON COLUMN cards.account_id IS 'Account ID from CARD-ACCT-ID (PIC 9(11))';
COMMENT ON COLUMN cards.customer_id IS 'Customer ID from XREF-CUST-ID (PIC 9(09)) in CARDXREF';
COMMENT ON COLUMN cards.cvv_code IS 'CVV code from CARD-CVV-CD (PIC 9(03))';
COMMENT ON COLUMN cards.embossed_name IS 'Embossed name from CARD-EMBOSSED-NAME (PIC X(50))';
COMMENT ON COLUMN cards.expiration_date IS 'Expiration date from CARD-EXPIRATION-DATE (PIC X(10))';
COMMENT ON COLUMN cards.active_status IS 'Active status from CARD-ACTIVE-STATUS (Y=Active, N=Inactive, B=Blocked, E=Expired)';
COMMENT ON COLUMN cards.card_type IS 'Card type (CREDIT, DEBIT, etc.)';
COMMENT ON COLUMN cards.issue_date IS 'Card issue date';
