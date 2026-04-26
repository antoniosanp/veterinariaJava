CREATE TABLE IF NOT EXISTS "users" (
	"id" SERIAL NOT NULL,
	"email" VARCHAR(255) NOT NULL UNIQUE,
	"password" VARCHAR(255) NOT NULL,
	"nombre" VARCHAR(255) NOT NULL,
	PRIMARY KEY("id")
);




CREATE TABLE IF NOT EXISTS "veterinario" (
	"id_veterinario" SERIAL NOT NULL,
	"nombre" VARCHAR(255) NOT NULL,
	"email" VARCHAR(255) NOT NULL UNIQUE,
	PRIMARY KEY("id_veterinario")
);




CREATE TABLE IF NOT EXISTS "cliente" (
	"id_cliente" SERIAL NOT NULL,
	"nombre" VARCHAR(255) NOT NULL,
	"email" VARCHAR(255) NOT NULL UNIQUE,
	PRIMARY KEY("id_cliente")
);




CREATE TABLE IF NOT EXISTS "mascota" (
	"id_mascota" SERIAL NOT NULL,
	"especie" VARCHAR(255) NOT NULL,
	"edad" INTEGER NOT NULL,
	"nombre" VARCHAR(255) NOT NULL,
	"fk_cliente" INTEGER NOT NULL,
	PRIMARY KEY("id_mascota")
);




CREATE TABLE IF NOT EXISTS "cita" (
	"id_cita" SERIAL NOT NULL,
	"fecha" TIMESTAMP NOT NULL,
	"fk_veterinario" INTEGER NOT NULL,
	"fk_mascota" INTEGER NOT NULL,
	PRIMARY KEY("id_cita")
);




CREATE TABLE IF NOT EXISTS "diagnostico" (
	"id_diagnostico" SERIAL NOT NULL,
	"datalles" TEXT NOT NULL,
	"fk_cita" INTEGER NOT NULL UNIQUE,
	PRIMARY KEY("id_diagnostico")
);



ALTER TABLE "mascota"
ADD FOREIGN KEY("fk_cliente") REFERENCES "cliente"("id_cliente")
ON UPDATE NO ACTION ON DELETE NO ACTION;
ALTER TABLE "cita"
ADD FOREIGN KEY("fk_veterinario") REFERENCES "veterinario"("id_veterinario")
ON UPDATE NO ACTION ON DELETE NO ACTION;
ALTER TABLE "cita"
ADD FOREIGN KEY("fk_mascota") REFERENCES "mascota"("id_mascota")
ON UPDATE NO ACTION ON DELETE NO ACTION;
ALTER TABLE "diagnostico"
ADD FOREIGN KEY("fk_cita") REFERENCES "cita"("id_cita")
ON UPDATE NO ACTION ON DELETE NO ACTION;

alter table "cita"
add constraint unique_fecha_vet
unique ("fecha","fk_veterinario");

alter table "cita"
add constraint unique_fecha_mascota
unique ("fecha","fk_mascota");