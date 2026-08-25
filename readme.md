Sistema de Procesamiento Batch de Datos Financieros
Descripción General

Este proyecto es una aplicación desarrollada con Spring Boot y Spring Batch diseñada para la automatización, procesamiento y migración eficiente de datos financieros desde archivos planos (.csv) hacia una base de datos relacional (MySQL).

El sistema está construido bajo una arquitectura modular que garantiza el filtrado, validación y transformación automatizada de grandes volúmenes de datos mediante procesos independientes (Jobs).
Estructura y Arquitectura del Proyecto

El código fuente se organiza dentro del paquete principal com.duoc.batch_demo bajo tres capas clave de responsabilidad:

En model, los archivos se encargan de representar las entidades de datos de la aplicación mediante clases Java con sus respectivos atributos, getters y setters, así logrando mapear la estructura de las tablas de la base de datos y las filas de los archivos CSV hacia objetos manipulables en el código.

En config, los archivos se encargan de definir la orquestación y flujo de trabajo de Spring Batch mediante la declaración de Beans (FlatFileItemReader, JdbcBatchItemWriter, Step y Job), así logrando configurar cómo se leen las fuentes de entrada, cómo se procesan y en qué orden se ejecutan las tareas.

En processor, los archivos se encargan de aplicar la lógica de negocio, validaciones y transformaciones a cada registro individual mediante la implementación de la interfaz ItemProcessor, así logrando filtrar datos inválidos, calcular montos o convertir la información antes de que sea escrita en la base de datos.

Flujos de Procesamiento (Jobs)

El sistema ejecuta de manera secuencial tres procesos batch independientes:

    transaccionesJob: Carga y valida las transacciones recibidas, omitiendo los registros con montos corruptos o fuera de norma antes de insertarlos en la tabla transacciones_procesadas.

    interesesJob: Calcula y aplica los intereses correspondientes a cada cuenta según sus condiciones, almacenando los resultados en intereses_procesados.

    cuentasAnualesJob: Consolida y consolida los datos históricos anuales en la tabla cuentas_anuales_procesadas.

Requisitos de Entorno y Despliegue

    Java 21 / Maven
    Docker Desktop (para la gestión del contenedor de base de datos)
    MySQL 8.0 (desplegado vía docker-compose)

Guía Rápida de Ejecución

 Paso 1: Limpiar la carpeta del proyecto
.\mvnw clean compile -U

Paso 2: Levantar base de datos en docker
docker compose up -d

Paso 3: Inicializar la aplicación
.\mvnw spring-boot:run 

Paso 4: Iniciar el servidor mysql
docker exec -it batch-mysql mysql -u root -proot batch_db

Paso 5: Ejecutar los comandos de consultas

SELECT * FROM transacciones_procesadas; 

SELECT * FROM intereses_procesados; 

SELECT * FROM cuentas_anuales_procesadas;


Paso 6: Salir de las consultas
EXIT;

Características Técnicas
•	Escalamiento: Procesamiento paralelo en 3 hilos (TaskExecutor) con tamaño de chunk(5).
•	Tolerancia a Fallos: Omisión y reintentos mediante FileVerificationSkipper e InvalidDataException.
•	Auditoría: Monitoreo mediante JobCompletionListener y TransaccionSkipListener.

