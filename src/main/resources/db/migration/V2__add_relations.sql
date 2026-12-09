ALTER TABLE access_permissions ADD CONSTRAINT fk_permission_user
    FOREIGN KEY (user_id) REFERENCES access_users(id);
ALTER TABLE access_permissions ADD CONSTRAINT fk_permission_resource
    FOREIGN KEY (resource_id) REFERENCES access_resources(id);
ALTER TABLE access_permissions ADD CONSTRAINT uk_permission_action
    UNIQUE (user_id, resource_id, action);

CREATE INDEX idx_permission_resource ON access_permissions(resource_id);
