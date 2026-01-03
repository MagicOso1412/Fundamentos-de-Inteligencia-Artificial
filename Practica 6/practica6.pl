:- dynamic tiene/1.

main :-
      welcome, nl, opciones, nl, write('Indica tu opcion: '),
      read(Opcion),
      (
            Opcion = 1 -> consulta, nl, nl, despedida;
            Opcion = 2 -> halt
      ).

welcome :-
      writeln('Bienvenido a nuestra plataforma de orientacion vocacional!'),
      writeln('=================================================================================='),
      writeln('Estoy aqui para ofrecerte recomendaciones basadas en tus intereses y habilidades.'),
      writeln('Sin embargo, ten en cuenta que mis sugerencias deben ser consideradas como tal.'),
      writeln('Te invito a reflexionar sobre ellas y tomar la decision que mejor se adapte a ti.'),
      writeln('Listo para explorar las posibilidades de tu futuro profesional? Comencemos!').

despedida :- writeln('Gracias por utilizar nuestra plataforma de orientacion vocacional!'), writeln('Esperamos haberte ayudado a aclarar tus dudas y a tomar una decision informada.'), writeln('Hasta la proxima!').

opciones :- writeln('Opciones disponibles:'), writeln('1. Consultar recomendacion de carrera'), writeln('2. Salir del programa').

consulta :- limpiarMemoria, consultaCarrera(Carrera), mostrarRecomendacion(Carrera), mostrarDetallesTiene(Carrera).

consulta:-write('No hay suficiente conocimiento para elaborar una respuesta.').

consultaCarrera(Carrera) :- obtenerCarreraEspecificaciones(Carrera, ListEspecificaciones), pruedaEspecificaciones(Carrera,ListEspecificaciones).
obtenerCarreraEspecificaciones(TipoCarrera, ListEspecificaciones) :- rules(carrera(TipoCarrera),especificaciones(ListEspecificaciones)).

limpiarMemoria:- retractall(tiene(_)).

pruedaEspecificaciones(_, []).
pruedaEspecificaciones(Carrera, [Head | Tail]) :- pruebaTiene(Carrera, Head), pruedaEspecificaciones(Carrera, Tail).

pruebaTiene(_, Especificacion) :- tiene(Especificacion).
pruebaTiene(Carrera, Especificacion) :- not(tiene(is_false(Especificacion))), preguntaTiene(Carrera, Especificacion, Respuesta), Respuesta = si.

preguntaTiene(Carrera, Especificacion, Respuesta) :- write('Usted Tiene '), write(Especificacion), write(" ") , read(Reply), declararTiene(Carrera, Especificacion, Reply, Respuesta).

declararTiene(_, Especificacion, si, si) :- asserta(tiene(Especificacion)).
declararTiene(_, Especificacion, no, no) :- asserta(tiene(is_false(Especificacion))).

mostrarRecomendacion(Carrera) :- nl,nl,write('Una carrera recomendada para ti es la carrera: '), write(Carrera), write('.'), nl.
mostrarDetallesTiene(Carrera) :- mostrarDetalles(Respuesta), imprimirDetallesTiene(Carrera, Respuesta).

mostrarDetalles(Respuesta) :- nl,write('Mostrar Detalles de la Seleccion (si/no): '),
    read(RespuestaUsuario), comprobarRespuesta(RespuestaUsuario, Respuesta).

comprobarRespuesta(si, si).
comprobarRespuesta(no, no).
comprobarRespuesta(_, Respuesta):- write('Debes Contestar (si/no).'),
mostrarDetalles(Respuesta).

imprimirDetallesTiene(_, no).
imprimirDetallesTiene(Carrera, si) :-
    rules(carrera(Carrera), especificaciones(ListaDeEspecificaciones)),
    writeln('La recomendacion se basa en las siguientes cualidades o habilidades que tienes:'),
    mostrarEspecifiacionesUser(ListaDeEspecificaciones).

mostrarEspecifiacionesUser([]).
mostrarEspecifiacionesUser([Head | Tail]) :- write('- '), writeln(Head), mostrarEspecifiacionesUser(Tail).

rules(carrera('Arquitectura'),
      especificaciones(['Creatividad en el diseno', 'Interes en el arte y la estetica', 'Habilidad para visualizar espacios tridimensionales', 'Capacidad para trabajar con diferentes materiales', 'Conocimiento de normativas de construccion'])).

rules(carrera('Biologia'),
      especificaciones(['Interes en la investigación cientifica', 'Habilidad para el análisis y la síntesis de datos' , 'Capacidad para trabajar en laboratorio', 'Interes en la diversidad de la vida', 'Conocimientos en genetica y ecologia'])).

rules(carrera('Periodismo'),
      especificaciones(['Habilidad para investigar y entrevistar', 'Interes en la actualidad y los medios de comunicacion', 'Capacidad para escribir de manera clara y concisa', 'Empatia y habilidades de comunicacion', 'Curiosidad y capacidad para buscar la verdad'])).

rules(carrera('Nutricion'),
      especificaciones(['Interes en la salud y la alimentacion', 'Habilidad para analizar y planificar dietas', 'Capacidad para trabajar con personas y comunidades', 'Conocimiento de bioquímica y fisiología humana', 'Interes en promover habitos alimenticios saludables'])).

rules(carrera('Medicina'),
      especificaciones(['Interes en ciencias biologicas', 'Habilidad para el estudio intensivo', 'Capacidad para trabajar bajo presion', 'Empatia y habilidades de comunicacion', 'Interes en ayudar a los demás'])).

rules(carrera('Ingenieria Civil'),
      especificaciones(['Habilidad para resolver problemas', 'Interes en matematicas y fisica', 'Capacidad para visualizar estructuras', 'Habilidad para trabajar en equipo', 'Interes en diseño y construccion'])).

rules(carrera('Psicologia'),
      especificaciones(['Empatia y habilidades de escucha', 'Interes en el comportamiento humano', 'Capacidad para mantener la confidencialidad', 'Habilidad para analizar y sintetizar informacion', 'Interes en ayudar a otros a superar problemas'])).

rules(carrera('Ciencias de la Computacion'),
      especificaciones(['Interes en tecnologia y programacion', 'Habilidad para resolver problemas logicos','Capacidad para aprender nuevos lenguajes de programacion', 'Creatividad en la resolución de problemas','Habilidad para trabajar en equipo'])).

rules(carrera('Derecho'),
      especificaciones(['Habilidad para el razonamiento logico', 'Capacidad para analizar y argumentar','Interes en la justicia y los derechos humanos', 'Habilidad para investigar y presentar casos', 'Habilidad para comunicarse de manera efectiva'])).

rules(carrera('Administracion de Empresas'),
      especificaciones(['Habilidad para tomar decisiones bajo presion', 'Interes en estrategias de negocios', 'Capacidad para liderar equipos', 'Habilidad para analizar datos financieros', 'Interes en el funcionamiento de las organizaciones'])).
