Tecnologías Utilizadas:
•	Backend: Java 17, Spring Boot 3.2.5.
•	Seguridad: Spring Security, JWT (JJWT 0.11.5), BCrypt.
•	Base de Datos: MySQL, Spring Data JPA.
•	Frontend: Thymeleaf, Bootstrap 5, Javascript, HTML5/CSS3.
•	Extras: Generación de PDF (iText).
Instrucciones de Despliegue:
1.	Clonar el repositorio.
2.	Configurar la base de datos MySQL creando un esquema llamado mi_web_db15.
3.	Actualizar application.properties con sus credenciales locales.
4.	Ejecutar la aplicación (ProyectoWebSpringApplication). Spring Boot inicializará automáticamente los productos de ejemplo si la tabla está vacía16.
5.	Acceder a http://localhost:8080.
Usuarios de Prueba:
•	Se pueden registrar nuevos usuarios desde el formulario /registro.
•	El sistema encriptará automáticamente la contraseña y asignará el rol USER17.

