INSERT INTO provider (name, contact_email) VALUES
    ('Dubai National Insurance', 'contact@dni.ae'),
    ('Gulf Insurance',           'info@gulfins.ae'),
    ('Orient Insurance',         'support@orientins.ae')
ON CONFLICT (name) DO NOTHING;
