
-- Garages
INSERT INTO garages (id, name, street, city, postal_code, phone_number, email)
VALUES (1, 'Garage Centre Casablanca', '15 Boulevard Mohammed V', 'Casablanca', '20000', '0522000000', 'contact-casablanca@renault.ma');

INSERT INTO garages (id, name, street, city, postal_code, phone_number, email)
VALUES (2, 'Garage Rabat Agdal', '45 Avenue Fal Ould Oumeir', 'Rabat', '10000', '0537000000', 'contact-rabat@renault.ma');

INSERT INTO garages (id, name, street, city, postal_code, phone_number, email)
VALUES (3, 'Garage Marrakech Guéliz', '120 Avenue Mohammed VI', 'Marrakech', '40000', '0524000000', 'contact-marrakech@renault.ma');

-- Vehicles
INSERT INTO vehicles (id, brand, model, production_year, fuel_type, garage_id)
VALUES (1, 'Renault', 'Clio', 2023, 'ESSENCE', 1);
INSERT INTO vehicles (id, brand, model, production_year, fuel_type, garage_id)
VALUES (2, 'Renault', 'Megane', 2022, 'DIESEL', 1);
INSERT INTO vehicles (id, brand, model, production_year, fuel_type, garage_id)
VALUES (3, 'Renault', 'Captur', 2023, 'HYBRIDE', 1);

INSERT INTO vehicles (id, brand, model, production_year, fuel_type, garage_id)
VALUES (4, 'Renault', 'Clio', 2022, 'ESSENCE', 2);
INSERT INTO vehicles (id, brand, model, production_year, fuel_type, garage_id)
VALUES (5, 'Dacia', 'Duster', 2022, 'DIESEL', 2);

INSERT INTO vehicles (id, brand, model, production_year, fuel_type, garage_id)
VALUES (6, 'Renault', 'Twingo', 2021, 'ESSENCE', 3);

-- Accessories
INSERT INTO accessories (id, name, description, price, type, vehicle_id)
VALUES (1, 'GPS Intégré', 'Système de navigation avec cartographie Maroc', 599.99, 'CAR_RADIO', 1);
