# 05 — Evaluación de `demo.html` y propuesta para presentación

**Versión:** 1.0  
**Estado:** Revisión funcional y técnica de la demo proporcionada

## 1. Evaluación general

La demo funciona como maqueta visual para conversar con el colegio. El encabezado, la búsqueda, los filtros y la vista dividida entre lista y ficha ayudan a imaginar el trabajo diario. La estructura de estudiante, representante y año lectivo también plantea preguntas útiles para validar el producto.

No conviene usar su almacenamiento y lógica como base de la aplicación institucional. La demo es una página aislada, no una aplicación con cuentas, persistencia compartida ni permisos.

## 2. Elementos que conviene conservar como referencia

- Búsqueda visible y filtro por estado/curso cuando exista matrícula registrada.
- Lista de estudiantes y una ficha con información relacionada.
- Acciones administrativas claras y confirmación antes de archivar.
- Navegación responsive para pantallas pequeñas.
- Contexto del año lectivo en las vistas académicas, alimentado desde el sistema.

La versión funcional debe obtener cada dato desde PostgreSQL y verificar permisos en servidor.

## 3. Riesgos que deben corregirse antes de usar datos reales

- **Datos solo en el navegador:** `localStorage` no ofrece acceso multiusuario, respaldo central ni integridad transaccional.
- **Archivos dentro de `localStorage`:** los `dataUrl` convierten archivos a texto y los dejan bajo el perfil del navegador; no hay almacenamiento privado ni controles del servidor.
- **Borrado definitivo:** `deleteSelected()` elimina el registro completo y no conserva historial. La aplicación usa archivo/restauración.
- **HTML construido con datos:** nombres y otros valores se interpolan en `innerHTML` y `document.write`. Un valor manipulado podría inyectar HTML o JavaScript.
- **Sin autenticación ni auditoría:** cualquier persona con acceso al navegador puede ver y cambiar datos; tampoco se identifica quién hizo una operación.
- **Reglas académicas inventadas:** materias, calificaciones, promedio de aprobación, estado de promoción y años están codificados en JavaScript.
- **Documentos y certificados simulados:** subir un archivo no valida ni guarda el documento en un servidor institucional; imprimir un certificado no registra emisión ni garantiza plantilla, firma o numeración oficiales.
- **Identificación rígida:** el formulario exige diez caracteres para toda identificación, aunque los requisitos todavía deben confirmar tipos y excepciones.
- **Oferta académica codificada:** cursos, paralelos y años son listas fijas, no datos configurables.

En particular, `8vo BGU`, `9no BGU` y `10mo BGU` deben revisarse: la normativa ecuatoriana ubica primero a décimo dentro de Educación General Básica y luego el nivel de Bachillerato. El colegio debe validar los nombres concretos que usa para sus ofertas. [Reglamento General a la LOEI, arts. 129–130](https://educacion.gob.ec/wp-content/uploads/downloads/2024/03/DECRETO-EJECUTIVO-675-2023.pdf#page=47)

## 4. Alcance que se puede presentar como MVP

La versión implementada debe mostrar con datos ficticios:

1. Ingreso de la cuenta inicial de administrador.
2. Registro, búsqueda, edición, archivo y restauración de estudiantes.
3. Validación de identificación duplicada.
4. Registro de quién creó, modificó o archivó un expediente.
5. Persistencia en PostgreSQL y permisos aplicados en servidor.

Representantes y matrículas son el siguiente bloque funcional. Notas, documentos y certificados no deben mostrarse como operativos hasta contar con sus reglas y almacenamiento institucionales.

## 5. Datos para la presentación

Usar exclusivamente estudiantes ficticios, con identificaciones no válidas y datos de contacto inventados. No reutilizar nombres, números o calificaciones de la demo como si fueran registros reales. La cuenta inicial se configura fuera del repositorio y se cambia al primer ingreso.
