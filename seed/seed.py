#!/usr/bin/env python3
"""Datos de demo del Sistema Clinica (HCE): 5 bases, una por microservicio.

Uso (con `docker compose up -d` corriendo; NO hace falta compilar los servicios):
    python3 seed/seed.py

1. Aplica las migraciones Flyway de cada servicio con la imagen oficial (misma version que
   Spring Boot 3.3.4), incluida `flyway_schema_history`, asi los servicios arrancan sin migrar.
2. Inserta datos coherentes entre servicios:
   - profesional_id / usuario_id = `sub` de Keycloak de dr.garcia y enf.lopez (ids fijos en el realm),
     que es lo que el frontend envia como profesionalId.
   - Recetas activas sin contraindicar las alergias del expediente.
   - Una entrada de expediente que corrige a otra (entrada_anterior_id).
   - Citas pasadas (COMPLETADA / NO_ASISTIO / CANCELADA) y futuras (PROGRAMADA / CONFIRMADA).
   - Auditoria de las acciones anteriores.

Idempotente: si ya hay pacientes, no inserta nada. Deterministico (UUIDs v5).
"""

import subprocess
import sys
import uuid
from datetime import date, datetime, time, timedelta
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
NETWORK = "historia-clinica-electronica_default"
FLYWAY_IMAGE = "flyway/flyway:10.10.0"

DBS = {
    "pacientes": ("pacientes-service", "hce-postgres-pacientes", "pacientes_db", "pacientes_user", "pacientes_pass"),
    "expedientes": ("expedientes-service", "hce-postgres-expedientes", "expedientes_db", "expedientes_user", "expedientes_pass"),
    "citas": ("citas-service", "hce-postgres-citas", "citas_db", "citas_user", "citas_pass"),
    "recetas": ("recetas-service", "hce-postgres-recetas", "recetas_db", "recetas_user", "recetas_pass"),
    "auditoria": ("auditoria-service", "hce-postgres-auditoria", "auditoria_db", "auditoria_user", "auditoria_pass"),
}

# Ids fijos definidos en keycloak/import/*.json
DR_GARCIA = uuid.UUID("a1b2c3d4-0001-4000-8000-000000000001")
ENF_LOPEZ = uuid.UUID("a1b2c3d4-0002-4000-8000-000000000002")
ADMIN = uuid.UUID("a1b2c3d4-0003-4000-8000-000000000003")

NS = uuid.UUID("9c3e7a10-0000-4000-8000-000000000000")
NOW = datetime.now().replace(second=0, microsecond=0)
TODAY = NOW.date()


def uid(name: str) -> uuid.UUID:
    return uuid.uuid5(NS, name)


def q(v) -> str:
    if v is None:
        return "NULL"
    if isinstance(v, int):
        return str(v)
    if isinstance(v, datetime):
        return f"'{v.isoformat(sep=' ')}'"
    if isinstance(v, date):
        return f"'{v.isoformat()}'"
    return "'" + str(v).replace("'", "''") + "'"


def insert(table: str, rows: list[dict]) -> str:
    if not rows:
        return ""
    cols = list(rows[0])
    values = ",\n".join("(" + ", ".join(q(r[c]) for c in cols) + ")" for r in rows)
    return f"INSERT INTO {table} ({', '.join(cols)}) VALUES\n{values};\n"


def run(cmd: list[str], stdin: str | None = None) -> str:
    res = subprocess.run(cmd, input=stdin, capture_output=True, text=True)
    if res.returncode != 0:
        sys.exit(f"Error ejecutando {' '.join(cmd[:4])}...:\n{res.stderr or res.stdout}")
    return res.stdout


def psql(key: str, sql: str, quiet: bool = False) -> str:
    _, container, db, user, _ = DBS[key]
    args = ["docker", "exec", "-i", container, "psql", "-v", "ON_ERROR_STOP=1", "-U", user, "-d", db]
    return run(args + (["-At"] if quiet else []), stdin=sql)


def migrate_all() -> None:
    for service, container, db, user, pwd in DBS.values():
        out = run([
            "docker", "run", "--rm", "--network", NETWORK,
            "-v", f"{ROOT / service / 'src/main/resources/db/migration'}:/flyway/sql:ro",
            FLYWAY_IMAGE, f"-url=jdbc:postgresql://{container}:5432/{db}", f"-user={user}", f"-password={pwd}",
            "-locations=filesystem:/flyway/sql", "migrate",
        ])
        last = [l for l in out.splitlines() if "Successfully" in l or "up to date" in l]
        print(f"  flyway {db}: {last[-1].strip() if last else 'ok'}")


# ----------------------------------------------------------------------------- datos

PACIENTES = [
    # clave, nombres, apellidos, doc, nacimiento, genero, email
    ("torres", "Mario", "Torres Quispe", "DNI", "42587413", date(1979, 6, 12), "MASCULINO", "paciente.torres@hce.local"),
    ("salazar", "Lucia", "Salazar Rios", "DNI", "45896321", date(1988, 2, 25), "FEMENINO", "lucia.salazar@correo.pe"),
    ("huaman", "Jorge", "Huaman Cruz", "DNI", "08123654", date(1956, 9, 3), "MASCULINO", "jorge.huaman@correo.pe"),
    ("paredes", "Valeria", "Paredes Luna", "DNI", "71236985", date(2001, 4, 18), "FEMENINO", "valeria.paredes@correo.pe"),
    ("castro", "Mateo", "Castro Vega", "DNI", "90123456", date(2018, 8, 30), "MASCULINO", None),
    ("rojas", "Elena", "Rojas Medina", "DNI", "06547891", date(1949, 12, 7), "FEMENINO", "elena.rojas@correo.pe"),
    ("silva", "Daniel", "Silva Ortiz", "CARNET_EXTRANJERIA", "002345678", date(1992, 1, 21), "MASCULINO", "daniel.silva@correo.com"),
    ("navarro", "Camila", "Navarro Leon", "DNI", "47852369", date(1996, 10, 9), "FEMENINO", "camila.navarro@correo.pe"),
    ("ccori", "Alex", "Ccori Mamani", "PASAPORTE", "PB7654321", date(1985, 5, 15), "OTRO", "alex.ccori@correo.com"),
]

# (paciente, dias_atras, tipo, contenido, profesional)  -> orden cronologico por paciente
EXPEDIENTE = [
    ("torres", 400, "ALERGIA", "Alergia a penicilina: urticaria generalizada (2015).", DR_GARCIA),
    ("torres", 380, "DIAGNOSTICO", "Hipertension arterial esencial (CIE-10 I10).", DR_GARCIA),
    ("torres", 380, "PRESCRIPCION", "Losartan 50 mg cada 24 h, uso continuo.", DR_GARCIA),
    ("torres", 90, "RESULTADO_LABORATORIO", "Perfil lipidico: colesterol total 238 mg/dL, LDL 162 mg/dL, HDL 41 mg/dL, TG 180 mg/dL.", DR_GARCIA),
    ("torres", 89, "NOTA_EVOLUCION", "S: Refiere cefalea ocasional matutina. O: PA 148/92, FC 78, IMC 29.4. A: HTA no controlada, dislipidemia. P: Ajuste de losartan a 100 mg, iniciar atorvastatina 20 mg, dieta hiposodica, control en 3 meses.", DR_GARCIA),
    ("torres", 20, "NOTA_EVOLUCION", "S: Asintomatico, buena adherencia. O: PA 132/84. A: HTA en mejoria. P: Mantener tratamiento, repetir perfil lipidico.", DR_GARCIA),
    ("salazar", 200, "DIAGNOSTICO", "Hipotiroidismo primario (CIE-10 E03.9).", DR_GARCIA),
    ("salazar", 200, "RESULTADO_LABORATORIO", "TSH 8.9 uUI/mL (ref 0.4-4.0), T4 libre 0.7 ng/dL.", DR_GARCIA),
    ("salazar", 60, "RESULTADO_LABORATORIO", "TSH 3.1 uUI/mL. Control adecuado.", DR_GARCIA),
    ("huaman", 700, "DIAGNOSTICO", "Diabetes mellitus tipo 2 (CIE-10 E11.9).", DR_GARCIA),
    ("huaman", 700, "ALERGIA", "Alergia a sulfonamidas (rash cutaneo).", DR_GARCIA),
    ("huaman", 45, "RESULTADO_LABORATORIO", "HbA1c 8.4%, glucosa en ayunas 168 mg/dL, creatinina 1.1 mg/dL.", DR_GARCIA),
    ("huaman", 44, "NOTA_EVOLUCION", "S: Poliuria leve, olvida dosis nocturna. O: PA 136/80, peso 82 kg. A: DM2 con mal control. P: Reforzar adherencia, metformina 850 mg c/12h, control HbA1c en 3 meses, evaluacion oftalmologica.", DR_GARCIA),
    ("paredes", 30, "NOTA_EVOLUCION", "S: Dolor de garganta y fiebre de 38.5 por 2 dias. O: Faringe eritematosa con exudado, adenopatia cervical. A: Faringoamigdalitis bacteriana. P: Amoxicilina 500 mg c/8h por 10 dias.", ENF_LOPEZ),
    ("castro", 15, "NOTA_EVOLUCION", "S: Madre refiere tos y rinorrea de 4 dias, sin fiebre. O: T 36.9, sat 98%, pulmones limpios. A: Resfriado comun. P: Lavados nasales, hidratacion, signos de alarma explicados.", DR_GARCIA),
    ("rojas", 300, "DIAGNOSTICO", "Fibrilacion auricular permanente (CIE-10 I48.2).", DR_GARCIA),
    ("rojas", 300, "ALERGIA", "Alergia a AINEs (broncoespasmo con ibuprofeno).", DR_GARCIA),
    ("rojas", 10, "RESULTADO_LABORATORIO", "INR 2.4 (rango terapeutico 2-3).", ENF_LOPEZ),
    ("navarro", 7, "NOTA_EVOLUCION", "S: Ansiedad e insomnio desde hace 1 mes por carga laboral. O: Lucida, orientada, sin ideacion de dano. A: Trastorno de ansiedad leve. P: Higiene del sueno, derivacion a psicologia.", DR_GARCIA),
]

# Correccion: la entrada de Silva se registra mal y luego se corrige (entrada_anterior_id)
CORRECCION = ("silva", 5, "DIAGNOSTICO", "Gastritis aguda (CIE-10 K29.1).",
              "CORRECCION: Enfermedad por reflujo gastroesofagico (CIE-10 K21.9), no gastritis. Ver endoscopia.")

# (paciente, medicamento, dosis, frecuencia, dias, indicaciones, estado, dias_atras, profesional)
RECETAS = [
    ("torres", "Losartan", "100 mg", "cada 24 horas", 90, "Tomar por la manana.", "ACTIVA", 20, DR_GARCIA),
    ("torres", "Atorvastatina", "20 mg", "cada 24 horas", 90, "Tomar por la noche.", "ACTIVA", 89, DR_GARCIA),
    ("torres", "Losartan", "50 mg", "cada 24 horas", 90, None, "ANULADA", 380, DR_GARCIA),
    ("salazar", "Levotiroxina", "75 mcg", "cada 24 horas", 90, "En ayunas, 30 min antes del desayuno.", "ACTIVA", 60, DR_GARCIA),
    ("huaman", "Metformina", "850 mg", "cada 12 horas", 90, "Con los alimentos.", "ACTIVA", 44, DR_GARCIA),
    ("paredes", "Amoxicilina", "500 mg", "cada 8 horas", 10, "Completar el tratamiento aunque mejore.", "DISPENSADA", 30, ENF_LOPEZ),
    ("rojas", "Warfarina", "5 mg", "cada 24 horas", 30, "Control de INR mensual. Evitar AINEs.", "ACTIVA", 10, DR_GARCIA),
    ("rojas", "Paracetamol", "500 mg", "cada 8 horas si hay dolor", 5, "No exceder 3 g al dia.", "DISPENSADA", 40, DR_GARCIA),
    ("silva", "Omeprazol", "20 mg", "cada 24 horas", 30, "En ayunas.", "ACTIVA", 5, DR_GARCIA),
]

# (paciente, dias (negativo=pasado), hora, motivo, estado, notas, profesional)
CITAS = [
    ("torres", -89, 9, "Control de hipertension", "COMPLETADA", "Se ajusto tratamiento.", DR_GARCIA),
    ("torres", -20, 9, "Control de hipertension y resultados", "COMPLETADA", None, DR_GARCIA),
    ("huaman", -44, 10, "Control de diabetes", "COMPLETADA", None, DR_GARCIA),
    ("paredes", -30, 16, "Dolor de garganta y fiebre", "COMPLETADA", None, ENF_LOPEZ),
    ("castro", -15, 11, "Tos y congestion nasal en nino de 8 anos", "COMPLETADA", None, DR_GARCIA),
    ("navarro", -7, 15, "Ansiedad e insomnio", "COMPLETADA", None, DR_GARCIA),
    ("salazar", -12, 12, "Control de tiroides", "NO_ASISTIO", "Paciente no se presento ni aviso.", DR_GARCIA),
    ("ccori", -3, 10, "Chequeo general", "CANCELADA", "Cancelada por el paciente.", DR_GARCIA),
    # Futuras (algunos motivos sirven para probar el triage del AI Gateway)
    ("salazar", 1, 9, "Reprogramacion: control de tiroides", "CONFIRMADA", None, DR_GARCIA),
    ("huaman", 2, 10, "Control de diabetes y revision de HbA1c", "PROGRAMADA", None, DR_GARCIA),
    ("rojas", 1, 11, "Dolor de pecho y falta de aire desde ayer", "PROGRAMADA", "Agendada por recepcion; revisar urgencia.", DR_GARCIA),
    ("ccori", 3, 16, "Dolor de cabeza fuerte y vision borrosa", "PROGRAMADA", None, DR_GARCIA),
    ("castro", 5, 11, "Control de nino sano", "PROGRAMADA", None, DR_GARCIA),
    ("silva", 7, 17, "Seguimiento de reflujo", "CONFIRMADA", None, DR_GARCIA),
    ("navarro", 14, 15, "Seguimiento de ansiedad", "PROGRAMADA", None, DR_GARCIA),
    ("paredes", 4, 9, "Toma de presion y peso", "PROGRAMADA", None, ENF_LOPEZ),
    ("torres", 70, 9, "Control trimestral de hipertension", "PROGRAMADA", None, DR_GARCIA),
]


def build():
    pacientes, entradas, recetas, citas, auditoria = [], [], [], [], []

    def audit(servicio, entidad, entidad_id, accion, usuario, detalle, when):
        auditoria.append(dict(id=uuid.uuid4(), servicio_origen=servicio, entidad_afectada=entidad, entidad_id=str(entidad_id),
                              accion=accion, usuario_id=str(usuario), detalle=detalle, creado_en=when))

    for i, (k, nom, ape, td, doc, nac, genero, email) in enumerate(PACIENTES):
        created = NOW - timedelta(days=720 - i * 40)
        pid = uid(f"paciente:{k}")
        pacientes.append(dict(id=pid, nombres=nom, apellidos=ape, tipo_documento=td, numero_documento=doc,
                              fecha_nacimiento=nac, genero=genero, telefono=f"+51 98765{i:04d}",
                              email=email, direccion="Lima, Peru", created_at=created, updated_at=created))
        audit("pacientes-service", "Paciente", pid, "CREACION", ADMIN, f"Alta de paciente {nom} {ape}", created)

    for n, (k, dias, tipo, contenido, prof) in enumerate(EXPEDIENTE):
        when = NOW - timedelta(days=dias, minutes=-n)
        eid = uid(f"entrada:{n}")
        entradas.append(dict(id=eid, paciente_id=uid(f"paciente:{k}"), tipo=tipo, contenido=contenido,
                             profesional_id=prof, entrada_anterior_id=None, creado_en=when))
        audit("expedientes-service", "EntradaExpediente", eid, "CREACION", prof, f"{tipo} registrada", when)

    k, dias, tipo, original, corregida = CORRECCION
    orig_id, corr_id = uid("entrada:correccion-original"), uid("entrada:correccion")
    entradas.append(dict(id=orig_id, paciente_id=uid(f"paciente:{k}"), tipo=tipo, contenido=original,
                         profesional_id=DR_GARCIA, entrada_anterior_id=None, creado_en=NOW - timedelta(days=dias)))
    entradas.append(dict(id=corr_id, paciente_id=uid(f"paciente:{k}"), tipo=tipo, contenido=corregida,
                         profesional_id=DR_GARCIA, entrada_anterior_id=orig_id, creado_en=NOW - timedelta(days=dias - 1)))
    audit("expedientes-service", "EntradaExpediente", corr_id, "CREACION", DR_GARCIA,
          f"Correccion de la entrada {orig_id}", NOW - timedelta(days=dias - 1))

    for n, (k, med, dosis, frec, dur, ind, estado, dias, prof) in enumerate(RECETAS):
        created = NOW - timedelta(days=dias)
        rid = uid(f"receta:{n}")
        updated = created + timedelta(days=2) if estado == "DISPENSADA" else (created + timedelta(days=300) if estado == "ANULADA" else created)
        recetas.append(dict(id=rid, paciente_id=uid(f"paciente:{k}"), profesional_id=prof, medicamento=med, dosis=dosis,
                            frecuencia=frec, duracion_dias=dur, indicaciones=ind, estado=estado,
                            created_at=created, updated_at=min(updated, NOW)))
        audit("recetas-service", "Receta", rid, "CREACION", prof, f"{med} {dosis}", created)
        if estado != "ACTIVA":
            audit("recetas-service", "Receta", rid, "CAMBIO_ESTADO", prof, f"ACTIVA -> {estado}", min(updated, NOW))

    for n, (k, dias, hora, motivo, estado, notas, prof) in enumerate(CITAS):
        fecha_hora = datetime.combine(TODAY + timedelta(days=dias), time(hora, 0))
        created = min(fecha_hora, NOW) - timedelta(days=7)
        cid = uid(f"cita:{n}")
        updated = fecha_hora if fecha_hora < NOW and estado != "PROGRAMADA" else created
        citas.append(dict(id=cid, paciente_id=uid(f"paciente:{k}"), profesional_id=prof, fecha_hora=fecha_hora,
                          motivo=motivo, estado=estado, notas=notas, created_at=created, updated_at=updated))
        audit("citas-service", "Cita", cid, "CREACION", ENF_LOPEZ, f"Cita {fecha_hora:%Y-%m-%d %H:%M} - {motivo}", created)
        if estado != "PROGRAMADA":
            audit("citas-service", "Cita", cid, "CAMBIO_ESTADO", prof, f"PROGRAMADA -> {estado}", updated)

    # Consultas de expediente (lecturas) por el medico
    for k in ("torres", "huaman", "rojas"):
        audit("expedientes-service", "Paciente", uid(f"paciente:{k}"), "CONSULTA", DR_GARCIA, "Consulta de expediente completo",
              NOW - timedelta(hours=3))

    auditoria.sort(key=lambda a: a["creado_en"])
    return pacientes, entradas, recetas, citas, auditoria


def main() -> None:
    print("1) Migraciones Flyway")
    migrate_all()

    if psql("pacientes", "SELECT count(*) FROM pacientes;", quiet=True).strip() != "0":
        print("Ya hay pacientes; no se insertan datos de demo otra vez.")
        return

    pacientes, entradas, recetas, citas, auditoria = build()
    print("2) Datos")
    psql("pacientes", "BEGIN;\n" + insert("pacientes", pacientes) + "COMMIT;")
    psql("expedientes", "BEGIN;\n" + insert("entradas_expediente", entradas) + "COMMIT;")
    psql("recetas", "BEGIN;\n" + insert("recetas", recetas) + "COMMIT;")
    psql("citas", "BEGIN;\n" + insert("citas", citas) + "COMMIT;")
    psql("auditoria", "BEGIN;\n" + insert("registros_auditoria", auditoria) + "COMMIT;")
    print(f"  {len(pacientes)} pacientes, {len(entradas)} entradas de expediente, {len(recetas)} recetas, "
          f"{len(citas)} citas, {len(auditoria)} registros de auditoria")
    print("  Usuarios Keycloak (password en el realm): dr.garcia / enf.lopez / admin.sistema / paciente.torres")


if __name__ == "__main__":
    main()
