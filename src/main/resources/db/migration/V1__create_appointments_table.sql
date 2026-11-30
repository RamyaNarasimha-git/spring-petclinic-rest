CREATE TABLE appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pet_id INT NOT NULL,
    owner_id INT NOT NULL,
    vet_id INT,
    type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    slot_start_utc TIMESTAMP NOT NULL,
    slot_end_utc TIMESTAMP NOT NULL,
    requested_at_utc TIMESTAMP NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    contact_value VARCHAR(255) NOT NULL,
    meeting_url VARCHAR(500),
    session_id VARCHAR(100),
    client_time_zone VARCHAR(50),
    version INT DEFAULT 0,
    CONSTRAINT fk_appointments_pet FOREIGN KEY (pet_id) REFERENCES pets(id),
    CONSTRAINT fk_appointments_vet FOREIGN KEY (vet_id) REFERENCES vets(id),
    CONSTRAINT uk_vet_slot_status UNIQUE (vet_id, slot_start_utc, status)
);

CREATE INDEX idx_appointments_pet ON appointments(pet_id);
CREATE INDEX idx_appointments_owner ON appointments(owner_id);
CREATE INDEX idx_appointments_vet_slot ON appointments(vet_id, slot_start_utc, status);
