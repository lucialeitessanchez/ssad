-- phpMyAdmin SQL Dump
-- version 5.1.1deb5ubuntu1
-- https://www.phpmyadmin.net/
--
-- Servidor: localhost:3306
-- Tiempo de generación: 29-07-2024 a las 13:37:42
-- Versión del servidor: 8.0.36-0ubuntu0.22.04.1
-- Versión de PHP: 8.1.29

SET FOREIGN_KEY_CHECKS=0;
SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `ssad_pre_prod`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `application_user`
--

DROP TABLE IF EXISTS `application_user`;
CREATE TABLE `application_user` (
  `id` bigint NOT NULL,
  `version` int NOT NULL,
  `hashed_password` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `name` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `profile_picture` mediumblob,
  `username` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `archivo_adjunto`
--

DROP TABLE IF EXISTS `archivo_adjunto`;
CREATE TABLE `archivo_adjunto` (
  `id` bigint NOT NULL,
  `data` mediumblob,
  `fecha_hora_subida` varchar(25) COLLATE latin1_spanish_ci DEFAULT NULL,
  `id_owner` bigint DEFAULT NULL,
  `origen` varchar(35) COLLATE latin1_spanish_ci DEFAULT NULL,
  `mime_type` varchar(60) COLLATE latin1_spanish_ci DEFAULT NULL,
  `nombre_archivo` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `tamanio_archivo` varchar(15) COLLATE latin1_spanish_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `beneficio`
--

DROP TABLE IF EXISTS `beneficio`;
CREATE TABLE `beneficio` (
  `id` bigint NOT NULL,
  `beneficio_sino` enum('En trámite','No otorgado','Otorgado','Suspendido','Dado de baja') COLLATE latin1_spanish_ci DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `fecha_inicio_cobro` date DEFAULT NULL,
  `nro_expte5110` varchar(110) COLLATE latin1_spanish_ci DEFAULT NULL,
  `obs_stafe_mas` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL,
  `tipo_beneficio_nomencladora` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `derivacion`
--

DROP TABLE IF EXISTS `derivacion`;
CREATE TABLE `derivacion` (
  `derivacion_id` int NOT NULL,
  `fecha_alta` datetime(6) DEFAULT NULL,
  `fecha_baja` datetime(6) DEFAULT NULL,
  `fecha_derivacion` date DEFAULT NULL,
  `institucion_destino` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `motivo` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `equipo_id_destino_id` int DEFAULT NULL,
  `equipo_id_origen_id` int DEFAULT NULL,
  `situacion_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `educacion`
--

DROP TABLE IF EXISTS `educacion`;
CREATE TABLE `educacion` (
  `id` bigint NOT NULL,
  `cursa_actualmente` bit(1) DEFAULT NULL,
  `fecha_baja` datetime(6) DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `observaciones_eempa` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `sabe_del_eempa` bit(1) DEFAULT NULL,
  `taller_cual` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `max_nivel_estudios_nomencladora_id` int DEFAULT NULL,
  `nivel_estudios_nomencladora_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `equipo`
--

DROP TABLE IF EXISTS `equipo`;
CREATE TABLE `equipo` (
  `equipo_id` int NOT NULL,
  `fecha_baja` datetime(6) DEFAULT NULL,
  `mail_equipo` varchar(155) COLLATE latin1_spanish_ci DEFAULT NULL,
  `nombre_equipo` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `localidad_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `ficha`
--

DROP TABLE IF EXISTS `ficha`;
CREATE TABLE `ficha` (
  `ficha_id` int NOT NULL,
  `fecha_alta` date DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `fecha_creacion` date DEFAULT NULL,
  `integrante_equipo_persona_persona_id` int DEFAULT NULL,
  `condicion_vida_nomencladora_id` int DEFAULT NULL,
  `equipo_equipo_id` int DEFAULT NULL,
  `integrante_equipo_integrante_equipo_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL,
  `tipo_contacto_nomencladora_id` int DEFAULT NULL,
  `tipo_ingreso_nomencladora_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `idgenerator`
--

DROP TABLE IF EXISTS `idgenerator`;
CREATE TABLE `idgenerator` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `integrante_equipo`
--

DROP TABLE IF EXISTS `integrante_equipo`;
CREATE TABLE `integrante_equipo` (
  `integrante_equipo_id` int NOT NULL,
  `fecha_alta` datetime(6) DEFAULT NULL,
  `fecha_baja` datetime(6) DEFAULT NULL,
  `nombres` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `equipo_equipo_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `intervencion`
--

DROP TABLE IF EXISTS `intervencion`;
CREATE TABLE `intervencion` (
  `intervencion_id` int NOT NULL,
  `accionesaseguir` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `estado` bit(1) DEFAULT NULL,
  `fecha_alta` date DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `fecha_intervencion` date DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `tipo` varchar(15) COLLATE latin1_spanish_ci DEFAULT NULL,
  `equipo_id` int DEFAULT NULL,
  `integrante_equipo_id` int DEFAULT NULL,
  `situacion_id` int DEFAULT NULL,
  `tipo_intervencion_nomencladora` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `localidad`
--

DROP TABLE IF EXISTS `localidad`;
CREATE TABLE `localidad` (
  `localidad_id` int NOT NULL,
  `departamento` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `localidad` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `nomencladora`
--

DROP TABLE IF EXISTS `nomencladora`;
CREATE TABLE `nomencladora` (
  `nomencladora_id` int NOT NULL,
  `descripcion` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `tipo_nomenclador` varchar(45) COLLATE latin1_spanish_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `persona`
--

DROP TABLE IF EXISTS `persona`;
CREATE TABLE `persona` (
  `id` bigint NOT NULL,
  `apellido` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `calle_legal` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `calle_residencia` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `cambio_registral` bit(1) DEFAULT NULL,
  `cant_hijos` int DEFAULT NULL,
  `cbu` varchar(60) COLLATE latin1_spanish_ci DEFAULT NULL,
  `cod_area` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `cod_area_otro` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `cuil` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `depto_interno_legal` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `depto_interno_real` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `edad1er_contacto` int DEFAULT NULL,
  `empresa_telf` varchar(20) COLLATE latin1_spanish_ci DEFAULT NULL,
  `empresa_telf_alt` varchar(20) COLLATE latin1_spanish_ci DEFAULT NULL,
  `estado_civil` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `f_nac` date DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `genero_cual` varchar(155) COLLATE latin1_spanish_ci DEFAULT NULL,
  `hijos` int DEFAULT NULL,
  `localidad_dni` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `mail` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `nombre` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `nro_legal` int DEFAULT NULL,
  `nro_residencia` int DEFAULT NULL,
  `nrodoc` varchar(8) COLLATE latin1_spanish_ci NOT NULL,
  `orientacion_cual` varchar(155) COLLATE latin1_spanish_ci DEFAULT NULL,
  `pronombre` bit(1) DEFAULT NULL,
  `telefono` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `telefono_otro` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `genero_nomencladora_id` int DEFAULT NULL,
  `localidad_real_id` int DEFAULT NULL,
  `orientacion_sexual_nomencladora_id` int DEFAULT NULL,
  `salud_salud_id` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `persona_conviviente`
--

DROP TABLE IF EXISTS `persona_conviviente`;
CREATE TABLE `persona_conviviente` (
  `persona_conviviente_id` int NOT NULL,
  `fecha_baja` date DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `vinculo` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `red_afectiva`
--

DROP TABLE IF EXISTS `red_afectiva`;
CREATE TABLE `red_afectiva` (
  `red_afectiva_id` int NOT NULL,
  `datos_contacto` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `nombres` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `relacion` varchar(46) COLLATE latin1_spanish_ci DEFAULT NULL,
  `tipo_red` varchar(18) COLLATE latin1_spanish_ci DEFAULT NULL,
  `ficha_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `respuesta_derivacion`
--

DROP TABLE IF EXISTS `respuesta_derivacion`;
CREATE TABLE `respuesta_derivacion` (
  `respuesta_derivacion_id` int NOT NULL,
  `fecha_alta` date DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `fecha_respuesta` date DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `respuesta` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `derivacion_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `salud`
--

DROP TABLE IF EXISTS `salud`;
CREATE TABLE `salud` (
  `id` bigint NOT NULL,
  `atencion_salud_mental` bit(1) DEFAULT NULL,
  `causa_asistencia` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `certificado_cud` bit(1) DEFAULT NULL,
  `cirugia_mod_corporal_nomencladora` varbinary(255) DEFAULT NULL,
  `consumo_sustancias` bit(1) DEFAULT NULL,
  `consumo_tratamiento` bit(1) DEFAULT NULL,
  `control_medico` bit(1) DEFAULT NULL,
  `cual` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `discapacidad_cual` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `discapacitado` bit(1) DEFAULT NULL,
  `efector_obrasocial` bit(1) DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `medico_cabecera` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `nro_cud` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `obs_consumo` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `obs_discapacidad` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `otros_trat` bit(1) DEFAULT NULL,
  `profesional_referencia` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `profesional_salud_mental` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `trat_cual` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `trat_hormonizacion_nomencladora_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `sample_person`
--

DROP TABLE IF EXISTS `sample_person`;
CREATE TABLE `sample_person` (
  `id` bigint NOT NULL,
  `version` int NOT NULL,
  `date_of_birth` date DEFAULT NULL,
  `email` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `first_name` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `important` bit(1) NOT NULL,
  `last_name` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `occupation` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `phone` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `role` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `situacion`
--

DROP TABLE IF EXISTS `situacion`;
CREATE TABLE `situacion` (
  `situacion_id` int NOT NULL,
  `descripcion_situacion` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `fecha_alta` date DEFAULT NULL,
  `fecha_contacto` date DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `referencia` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `equipo_id` int DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `integrante_equipo_id` int DEFAULT NULL,
  `motivo_contacto_nomencladora` int DEFAULT NULL,
  `tipo_contacto_nomencladora` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `trabajo`
--

DROP TABLE IF EXISTS `trabajo`;
CREATE TABLE `trabajo` (
  `id` bigint NOT NULL,
  `cual_cooperativa` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `cupo_laboral` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `fecha_baja` date DEFAULT NULL,
  `observaciones` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `pension_no_contributiva` bit(1) DEFAULT NULL,
  `trabajo_formal` bit(1) DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL,
  `tipo_ingreso_nomencladora_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
CREATE TABLE `user_roles` (
  `user_id` bigint NOT NULL,
  `roles` enum('USER','ADMIN') COLLATE latin1_spanish_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `vivienda`
--

DROP TABLE IF EXISTS `vivienda`;
CREATE TABLE `vivienda` (
  `id` bigint NOT NULL,
  `agua` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `agua_otro` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `condicion_bao` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `fecha_baja` varchar(45) COLLATE latin1_spanish_ci DEFAULT NULL,
  `gas` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `luz` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `zona_vivienda` varchar(255) COLLATE latin1_spanish_ci DEFAULT NULL,
  `condicion_vivienda_nomencladora_id` int DEFAULT NULL,
  `ficha_id` int DEFAULT NULL,
  `persona_id` bigint DEFAULT NULL,
  `tipo_vivienda_nomencladora_id` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_spanish_ci;

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `application_user`
--
ALTER TABLE `application_user`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `archivo_adjunto`
--
ALTER TABLE `archivo_adjunto`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `beneficio`
--
ALTER TABLE `beneficio`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKiqvvikp2w53bdjyhc3ik0gg0f` (`ficha_id`),
  ADD KEY `FK6n8cq937kgny0c8l5wl0ct9d6` (`persona_id`),
  ADD KEY `FK44bnxskpkesh2dwmmhbddxkkk` (`tipo_beneficio_nomencladora`);

--
-- Indices de la tabla `derivacion`
--
ALTER TABLE `derivacion`
  ADD PRIMARY KEY (`derivacion_id`),
  ADD KEY `FK7kck4ixy2ktw6g9thcbx2obh5` (`equipo_id_destino_id`),
  ADD KEY `FK36fxo7nlbcev2ycgydsot5bsy` (`equipo_id_origen_id`),
  ADD KEY `FK206fh2v9bwrv8df0efm052tvy` (`situacion_id`);

--
-- Indices de la tabla `educacion`
--
ALTER TABLE `educacion`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKnsti9uk370wjl2ufowwf349a9` (`ficha_id`),
  ADD KEY `FKcpmnpgrnbket1d30lp1ywe5b5` (`max_nivel_estudios_nomencladora_id`),
  ADD KEY `FK9cltl82lyhc7lt2qywoa01ot6` (`nivel_estudios_nomencladora_id`),
  ADD KEY `FK8co4tldnpfbl6l8oc06veg4jr` (`persona_id`);

--
-- Indices de la tabla `equipo`
--
ALTER TABLE `equipo`
  ADD PRIMARY KEY (`equipo_id`),
  ADD KEY `FKg40c1gwhe9robkxty8owf5c5q` (`localidad_id`);

--
-- Indices de la tabla `ficha`
--
ALTER TABLE `ficha`
  ADD PRIMARY KEY (`ficha_id`),
  ADD KEY `FKm6aewrgljy186lnx1veen0amx` (`condicion_vida_nomencladora_id`),
  ADD KEY `FK5web2g98gvm4ptltvdev4aycq` (`equipo_equipo_id`),
  ADD KEY `FKjjoeflxu7h8dsgoi5xdux8f5s` (`integrante_equipo_integrante_equipo_id`),
  ADD KEY `FKhm2neyk498gxosgno6p2h3x7x` (`persona_id`),
  ADD KEY `FKjkhydv998uebvkmmco11o1cys` (`tipo_contacto_nomencladora_id`),
  ADD KEY `FKx9nw7jyunxt3hig1k4d9pchw` (`tipo_ingreso_nomencladora_id`);

--
-- Indices de la tabla `integrante_equipo`
--
ALTER TABLE `integrante_equipo`
  ADD PRIMARY KEY (`integrante_equipo_id`),
  ADD KEY `FK5w7wo8qo0m823gtt7lwngcm9q` (`equipo_equipo_id`),
  ADD KEY `FKg6v1swm28u7ogy77k52ejyvpj` (`persona_id`),
  ADD KEY `FK598d0gjwd1swjp467psu4tt5o` (`user_id`);

--
-- Indices de la tabla `intervencion`
--
ALTER TABLE `intervencion`
  ADD PRIMARY KEY (`intervencion_id`),
  ADD KEY `FK5n9kkf9tc1lnjbl4ec551ei89` (`equipo_id`),
  ADD KEY `FKrnf4nmjb4qwkl4s0r6c8plt5x` (`integrante_equipo_id`),
  ADD KEY `FKqydp2hn262fj5r2ts6gpr3l9v` (`situacion_id`),
  ADD KEY `FKdah9cgcugsl8n0oyqtvj3qtir` (`tipo_intervencion_nomencladora`);

--
-- Indices de la tabla `localidad`
--
ALTER TABLE `localidad`
  ADD PRIMARY KEY (`localidad_id`);

--
-- Indices de la tabla `nomencladora`
--
ALTER TABLE `nomencladora`
  ADD PRIMARY KEY (`nomencladora_id`);

--
-- Indices de la tabla `persona`
--
ALTER TABLE `persona`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK9b4fiwyhrvjig04dyqj7mmdg2` (`genero_nomencladora_id`),
  ADD KEY `FKmxbadhkr18gtngglv4ncb2ex7` (`localidad_real_id`),
  ADD KEY `FK68195jon8xh7uq896bdo874t6` (`orientacion_sexual_nomencladora_id`),
  ADD KEY `FKqkri3dh35vt31i045qtrx3ryc` (`salud_salud_id`);

--
-- Indices de la tabla `persona_conviviente`
--
ALTER TABLE `persona_conviviente`
  ADD PRIMARY KEY (`persona_conviviente_id`),
  ADD KEY `FK13lxl2pwxrnbt7jvj7i444huc` (`ficha_id`),
  ADD KEY `FKkq593e6f8h8t6o1fu9dr6qnwh` (`persona_id`);

--
-- Indices de la tabla `red_afectiva`
--
ALTER TABLE `red_afectiva`
  ADD PRIMARY KEY (`red_afectiva_id`),
  ADD KEY `FKope7l2gogx9td5cxgucd91xr2` (`ficha_id`);

--
-- Indices de la tabla `respuesta_derivacion`
--
ALTER TABLE `respuesta_derivacion`
  ADD PRIMARY KEY (`respuesta_derivacion_id`),
  ADD KEY `FK1mmtifqt1qq8mbxit30cfvj3q` (`derivacion_id`);

--
-- Indices de la tabla `salud`
--
ALTER TABLE `salud`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKiifxbhpaut0tsmojvxfbipc5t` (`ficha_id`),
  ADD KEY `FKcnv1lvlcarbwpx09y2l1te1xp` (`trat_hormonizacion_nomencladora_id`);

--
-- Indices de la tabla `sample_person`
--
ALTER TABLE `sample_person`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `situacion`
--
ALTER TABLE `situacion`
  ADD PRIMARY KEY (`situacion_id`),
  ADD KEY `FKht3wtbm33cyb123jibgfjkn68` (`equipo_id`),
  ADD KEY `FK6bt2vpo5ialw7alyry0saojac` (`ficha_id`),
  ADD KEY `FKdjct3nkvnpoh698fpxtkro7nb` (`integrante_equipo_id`),
  ADD KEY `FK7kpw2c6k9g3j1uegoo9lga4cm` (`motivo_contacto_nomencladora`),
  ADD KEY `FK8102bmm5p5n72sq8svmepjw0f` (`tipo_contacto_nomencladora`);

--
-- Indices de la tabla `trabajo`
--
ALTER TABLE `trabajo`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKkewu2vml727ad46fya58aoxrm` (`ficha_id`),
  ADD KEY `FK6quru04yfpwewpj67j30mpbs0` (`persona_id`),
  ADD KEY `FKikld4j6yb451mcx8vhh9t5lo2` (`tipo_ingreso_nomencladora_id`);

--
-- Indices de la tabla `user_roles`
--
ALTER TABLE `user_roles`
  ADD KEY `FKq0h6vpf3crn504yyep1hdv0vc` (`user_id`);

--
-- Indices de la tabla `vivienda`
--
ALTER TABLE `vivienda`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKrkard7pp1akrwgxelle2o2lhq` (`condicion_vivienda_nomencladora_id`),
  ADD KEY `FK1ll3feimgktayf7eoxob873ue` (`ficha_id`),
  ADD KEY `FKshgwtc5q6tymugw55n0alh2xp` (`persona_id`),
  ADD KEY `FKa44aplyucdd2kldx5crxa46ru` (`tipo_vivienda_nomencladora_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `archivo_adjunto`
--
ALTER TABLE `archivo_adjunto`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `beneficio`
--
ALTER TABLE `beneficio`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `derivacion`
--
ALTER TABLE `derivacion`
  MODIFY `derivacion_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `educacion`
--
ALTER TABLE `educacion`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `equipo`
--
ALTER TABLE `equipo`
  MODIFY `equipo_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `ficha`
--
ALTER TABLE `ficha`
  MODIFY `ficha_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `integrante_equipo`
--
ALTER TABLE `integrante_equipo`
  MODIFY `integrante_equipo_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `intervencion`
--
ALTER TABLE `intervencion`
  MODIFY `intervencion_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `localidad`
--
ALTER TABLE `localidad`
  MODIFY `localidad_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `nomencladora`
--
ALTER TABLE `nomencladora`
  MODIFY `nomencladora_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `persona`
--
ALTER TABLE `persona`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `persona_conviviente`
--
ALTER TABLE `persona_conviviente`
  MODIFY `persona_conviviente_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `red_afectiva`
--
ALTER TABLE `red_afectiva`
  MODIFY `red_afectiva_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `respuesta_derivacion`
--
ALTER TABLE `respuesta_derivacion`
  MODIFY `respuesta_derivacion_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `salud`
--
ALTER TABLE `salud`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `situacion`
--
ALTER TABLE `situacion`
  MODIFY `situacion_id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `trabajo`
--
ALTER TABLE `trabajo`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `vivienda`
--
ALTER TABLE `vivienda`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `beneficio`
--
ALTER TABLE `beneficio`
  ADD CONSTRAINT `FK44bnxskpkesh2dwmmhbddxkkk` FOREIGN KEY (`tipo_beneficio_nomencladora`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FK6n8cq937kgny0c8l5wl0ct9d6` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`),
  ADD CONSTRAINT `FKiqvvikp2w53bdjyhc3ik0gg0f` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`);

--
-- Filtros para la tabla `derivacion`
--
ALTER TABLE `derivacion`
  ADD CONSTRAINT `FK206fh2v9bwrv8df0efm052tvy` FOREIGN KEY (`situacion_id`) REFERENCES `situacion` (`situacion_id`),
  ADD CONSTRAINT `FK36fxo7nlbcev2ycgydsot5bsy` FOREIGN KEY (`equipo_id_origen_id`) REFERENCES `equipo` (`equipo_id`),
  ADD CONSTRAINT `FK7kck4ixy2ktw6g9thcbx2obh5` FOREIGN KEY (`equipo_id_destino_id`) REFERENCES `equipo` (`equipo_id`);

--
-- Filtros para la tabla `educacion`
--
ALTER TABLE `educacion`
  ADD CONSTRAINT `FK8co4tldnpfbl6l8oc06veg4jr` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`),
  ADD CONSTRAINT `FK9cltl82lyhc7lt2qywoa01ot6` FOREIGN KEY (`nivel_estudios_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKcpmnpgrnbket1d30lp1ywe5b5` FOREIGN KEY (`max_nivel_estudios_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKnsti9uk370wjl2ufowwf349a9` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`);

--
-- Filtros para la tabla `equipo`
--
ALTER TABLE `equipo`
  ADD CONSTRAINT `FKg40c1gwhe9robkxty8owf5c5q` FOREIGN KEY (`localidad_id`) REFERENCES `localidad` (`localidad_id`);

--
-- Filtros para la tabla `ficha`
--
ALTER TABLE `ficha`
  ADD CONSTRAINT `FK5web2g98gvm4ptltvdev4aycq` FOREIGN KEY (`equipo_equipo_id`) REFERENCES `equipo` (`equipo_id`),
  ADD CONSTRAINT `FKhm2neyk498gxosgno6p2h3x7x` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`),
  ADD CONSTRAINT `FKjjoeflxu7h8dsgoi5xdux8f5s` FOREIGN KEY (`integrante_equipo_integrante_equipo_id`) REFERENCES `integrante_equipo` (`integrante_equipo_id`),
  ADD CONSTRAINT `FKjkhydv998uebvkmmco11o1cys` FOREIGN KEY (`tipo_contacto_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKm6aewrgljy186lnx1veen0amx` FOREIGN KEY (`condicion_vida_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKx9nw7jyunxt3hig1k4d9pchw` FOREIGN KEY (`tipo_ingreso_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`);

--
-- Filtros para la tabla `integrante_equipo`
--
ALTER TABLE `integrante_equipo`
  ADD CONSTRAINT `FK598d0gjwd1swjp467psu4tt5o` FOREIGN KEY (`user_id`) REFERENCES `application_user` (`id`),
  ADD CONSTRAINT `FK5w7wo8qo0m823gtt7lwngcm9q` FOREIGN KEY (`equipo_equipo_id`) REFERENCES `equipo` (`equipo_id`),
  ADD CONSTRAINT `FKg6v1swm28u7ogy77k52ejyvpj` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`);

--
-- Filtros para la tabla `intervencion`
--
ALTER TABLE `intervencion`
  ADD CONSTRAINT `FK5n9kkf9tc1lnjbl4ec551ei89` FOREIGN KEY (`equipo_id`) REFERENCES `equipo` (`equipo_id`),
  ADD CONSTRAINT `FKdah9cgcugsl8n0oyqtvj3qtir` FOREIGN KEY (`tipo_intervencion_nomencladora`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKqydp2hn262fj5r2ts6gpr3l9v` FOREIGN KEY (`situacion_id`) REFERENCES `situacion` (`situacion_id`),
  ADD CONSTRAINT `FKrnf4nmjb4qwkl4s0r6c8plt5x` FOREIGN KEY (`integrante_equipo_id`) REFERENCES `integrante_equipo` (`integrante_equipo_id`);

--
-- Filtros para la tabla `persona`
--
ALTER TABLE `persona`
  ADD CONSTRAINT `FK68195jon8xh7uq896bdo874t6` FOREIGN KEY (`orientacion_sexual_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FK9b4fiwyhrvjig04dyqj7mmdg2` FOREIGN KEY (`genero_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKmxbadhkr18gtngglv4ncb2ex7` FOREIGN KEY (`localidad_real_id`) REFERENCES `localidad` (`localidad_id`),
  ADD CONSTRAINT `FKqkri3dh35vt31i045qtrx3ryc` FOREIGN KEY (`salud_salud_id`) REFERENCES `salud` (`id`);

--
-- Filtros para la tabla `persona_conviviente`
--
ALTER TABLE `persona_conviviente`
  ADD CONSTRAINT `FK13lxl2pwxrnbt7jvj7i444huc` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`),
  ADD CONSTRAINT `FKkq593e6f8h8t6o1fu9dr6qnwh` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`);

--
-- Filtros para la tabla `red_afectiva`
--
ALTER TABLE `red_afectiva`
  ADD CONSTRAINT `FKope7l2gogx9td5cxgucd91xr2` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`);

--
-- Filtros para la tabla `respuesta_derivacion`
--
ALTER TABLE `respuesta_derivacion`
  ADD CONSTRAINT `FK1mmtifqt1qq8mbxit30cfvj3q` FOREIGN KEY (`derivacion_id`) REFERENCES `derivacion` (`derivacion_id`);

--
-- Filtros para la tabla `salud`
--
ALTER TABLE `salud`
  ADD CONSTRAINT `FKcnv1lvlcarbwpx09y2l1te1xp` FOREIGN KEY (`trat_hormonizacion_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKiifxbhpaut0tsmojvxfbipc5t` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`);

--
-- Filtros para la tabla `situacion`
--
ALTER TABLE `situacion`
  ADD CONSTRAINT `FK6bt2vpo5ialw7alyry0saojac` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`),
  ADD CONSTRAINT `FK7kpw2c6k9g3j1uegoo9lga4cm` FOREIGN KEY (`motivo_contacto_nomencladora`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FK8102bmm5p5n72sq8svmepjw0f` FOREIGN KEY (`tipo_contacto_nomencladora`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKdjct3nkvnpoh698fpxtkro7nb` FOREIGN KEY (`integrante_equipo_id`) REFERENCES `integrante_equipo` (`integrante_equipo_id`),
  ADD CONSTRAINT `FKht3wtbm33cyb123jibgfjkn68` FOREIGN KEY (`equipo_id`) REFERENCES `equipo` (`equipo_id`);

--
-- Filtros para la tabla `trabajo`
--
ALTER TABLE `trabajo`
  ADD CONSTRAINT `FK6quru04yfpwewpj67j30mpbs0` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`),
  ADD CONSTRAINT `FKikld4j6yb451mcx8vhh9t5lo2` FOREIGN KEY (`tipo_ingreso_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKkewu2vml727ad46fya58aoxrm` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`);

--
-- Filtros para la tabla `user_roles`
--
ALTER TABLE `user_roles`
  ADD CONSTRAINT `FKq0h6vpf3crn504yyep1hdv0vc` FOREIGN KEY (`user_id`) REFERENCES `application_user` (`id`);

--
-- Filtros para la tabla `vivienda`
--
ALTER TABLE `vivienda`
  ADD CONSTRAINT `FK1ll3feimgktayf7eoxob873ue` FOREIGN KEY (`ficha_id`) REFERENCES `ficha` (`ficha_id`),
  ADD CONSTRAINT `FKa44aplyucdd2kldx5crxa46ru` FOREIGN KEY (`tipo_vivienda_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKrkard7pp1akrwgxelle2o2lhq` FOREIGN KEY (`condicion_vivienda_nomencladora_id`) REFERENCES `nomencladora` (`nomencladora_id`),
  ADD CONSTRAINT `FKshgwtc5q6tymugw55n0alh2xp` FOREIGN KEY (`persona_id`) REFERENCES `persona` (`id`);
SET FOREIGN_KEY_CHECKS=1;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
