# Respaldo de la base de datos (RNF-06)

BiblioTec respalda `bd_bibliotec` una vez al dia con `mysqldump`. Cada respaldo es un
archivo `.sql` dentro de la carpeta `respaldos/` (no se sube a GitHub) y se conservan
los de los ultimos 7 dias.

## Configuracion (una sola vez)
1. Copie `scripts/respaldo.cnf.ejemplo` como `scripts/respaldo.cnf` y escriba el usuario
   y la contrasena de MySQL.
2. En `scripts/respaldo.bat`, revise que la ruta de `MYSQLDUMP` sea la de su instalacion.

## Ejecutar a mano (Windows)
```
scripts\respaldo.bat
```
Debe mostrar `[OK] Respaldo creado: ...` y aparecer un `.sql` en `respaldos\`.

## Programar el respaldo diario (Windows)
Abra el simbolo del sistema como administrador y ejecute, cambiando la ruta del proyecto:
```
schtasks /Create /TN "BiblioTec respaldo diario" /TR "C:\Proyecto\bibliotec\scripts\respaldo.bat" /SC DAILY /ST 02:00
```
Para comprobarla: `schtasks /Query /TN "BiblioTec respaldo diario"`.
Para probarla ya: `schtasks /Run /TN "BiblioTec respaldo diario"`.

## Linux o macOS
```
chmod +x scripts/respaldo.sh
crontab -e        # agregar la linea:
0 2 * * * /ruta/al/proyecto/scripts/respaldo.sh
```

## Restaurar un respaldo
```
mysql -u root -p bd_bibliotec < respaldos\bd_bibliotec_2026-12-06_0200.sql
```

## Nota sobre la nube
La base en TiDB Cloud tiene sus propios respaldos automaticos administrados por el
proveedor. Este script cubre la base local (MySQL).
