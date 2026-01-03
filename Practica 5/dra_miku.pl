% Base de conocimiento, Coloque aquí los predicados para representar el conocimiento

:- initialization main.
:- dynamic count/1.

count(0).

%-- Facts (alimentos)

%-- fruta
fruta('higos secos',275).
fruta('papaya picada',45).
fruta('melon',31).

%-- lacteo
lacteo('crema de leche',298).
lacteo('requeson',96).
lacteo('leche descremada',36).

%-- cereal
cereal('avena',367).
cereal('pan de centeno',241).
cereal('palomitas de maiz',14).

%-- ensalada
ensalada('huevo entero',162).
ensalada('ensalada pepino',85).
ensalada('pepino',12).


%-- bebida
bebida('jugo de naranja',45).
bebida('cafe',1).
bebida('agua natural',0).

%-- sopa
sopa('crema de espinaca',467).
sopa('pasta al huevo',368).
sopa('arroz blanco',354).
sopa('sopa de miso',140).

%-- carne
carne('chorizo',468).
carne('ensalada de pescado en tacos de lechuga',320).
carne('esparragos al vapor con huevo',270).
carne('pollo',134).

%-- postre
postre('avena',367).
postre('flan de huevo',126).
postre('higos',40).

%-- pan
pan('pan integral',241).
pan('pan de centeno',261).
pan('caqui',24).

%-- verdura
verdura('aceitunas verdes',132).
verdura('col de bruselas',54).
verdura('apio',20).


%-- Reglas

%-- DESAYUNO consta de fruta+lacteo+cereal
desayuno(LD, Tk):- fruta(F,Kf),lacteo(L,Kl), cereal(C,Kc),
      Tk is Kf+Kl+Kc, LD = [F,L,C].

%-- ALMUERZO consta de ensalada+bebida
almuerzo(LA,Tk):- ensalada(E,Ke),bebida(B,Kb),lacteo(L,Kl),
      Tk = Ke+Kb+Kl, LA = [E,B,L].

%-- COMIDA consta de bebida+sopa+carne+verdura+postre
comida(LC, Tk):- bebida(B,Kb),sopa(S,Ks),carne(C,Kc),verdura(V,Kv),postre(P,Kp),
      Tk is Kb+Kc+Ks+Kv+Kp, LC = [B,S,C,V,P].

%-- MERIENDA consta de fruta+lacteo
merienda(LM, Tk):- fruta(F,Kf),lacteo(L,Kl),
      Tk is Kf+Kl, LM = [F,L].

%-- CENA consta de pan+lacteo
cena(LE, Tk):- pan(P,Kp),lacteo(L,Kl),
      Tk is Kp+Kl, LE = [P,L].


%-- La combinacion de desayuno+almuerzo+(comida+merienda+cena) estan en el rango de K mas/menos 10%
muestra_dietas(K):- desayuno(LD,Dk),almuerzo(LA,Ak),comida(LC,Ck),merienda(LM,Mk),cena(LE,Ek),
      Tk = Dk + Ak + Ck + Mk + Ek, 
      %-- rango de calorias
      Tk >= K*0.9, Tk =< K*1.1,
      %-- porcentajes de las porciones
      Dk >= Tk*0.2, Dk =< Tk*0.3,
      Ak >= Tk*0.1, Ak =< Tk*0.15,
      Ck >= Tk*0.3, Ck =< Tk*0.4,
      Mk >= Tk*0.1, Mk =< Tk*0.15,
      Ek >= Tk*0.2, Ek =< Tk*0.25,
      %-- contador de dietas generadas
      count(N),
      %-- limita las opciones impresas
      N<10,
      N1 is N+1,retract(count(N)),
      assert(count(N1)),
      %-- escribe dietas
      nl,format('Dieta #~d (~d Kcal)',[N1,Tk]),
      nl,write('Desayuno: '),write(LD),
      nl,write('Almuerzo: '),write(LA),
      nl,write('Comida: '),write(LC),
      nl,write('Merienda: '),write(LM),
      nl,write('Cena: '),write(LE),
      nl,write('<<Press any key>>'),get_single_char(_),                                     fail.

%-- Ciclo principal
main:-repeat,
      pinta_menu,
      read(Opcion),
      ( 
            (Opcion=1,doImc,fail);
            (Opcion=2,doDieta,fail);
            (Opcion=3,
                  write('Gracias por utilizar mi programa'))
      ).

%-- Muestra el menú

pinta_menu:-nl,nl,
      writeln('===================================='),
      writeln('         DRA. MIKU HATSUNE'),
      writeln('          Medica Virtual'),
      writeln('   <<  Experta en Nutricion  >>'),
      writeln('===================================='),
      nl,writeln('       MENU PRINCIPAL'),
      nl,write('1 Calcular indice de masa corporal'),
      nl,write('2 Recomendar una dieta saludable'),
      nl,write('3 Salir'),
      nl,write('================================='),
      nl,write('Indique una opcion valida:').

%-- Regla para recomendar dietas

doDieta:-   nl, write('================================='),nl, 
            write('Elegiste: Nutriologo Artificial'),nl,
            write('Indique su peso en Kilogramos:'),read(Peso),
            write('Indique su edad en años: '),read(Edad),
            write('Indique su genero (1/Male, 2/Female):'),read(Sexo),
            nl,write('Usted tiene un metabolismo basal de: '),
                  (
                        (Sexo=1,Edad<25,MB is (Peso*24)+300,format('~2f',MB));
                        (Sexo=1,Edad>=45,MB is (Peso*24)-(((Edad-45)//10)*100),format('~2f',MB));
                        (Sexo=2,Edad<25,MB is (Peso*21.6)+300,format('~2f',MB));
                        (Sexo=2,Edad>=45,MB is (Peso*21.6)-(((Edad-45)//10)*100),format('~2f',MB))
                  ),
            retractall(count(_)),assert(count(0)),
            muestra_dietas(MB).

%-- Regla para calcular IMC

doImc:-     nl, write('================================='),nl,
            write('Elegiste: Calculo del Indice de Masa Corporal\n'),nl,
            write('Indique su peso en Kilogramos:'),read(Peso),
            write('Indique su estatura en Metros:'),read(Estatura),Estatura > 0,
            write('Indique su genero (1/Male, 2/Female):'),read(Sexo),
            IND is Peso/(Estatura*Estatura),
            nl,format('Su indice de masa corporal es: ~g',IND),
            nl,write('Diagnostico: '),
                  (
                        (Sexo=1,IND<17,write('usted tiene desnutricion!'));
                        (Sexo=1,IND>=17,IND<20,write('usted tiene bajo peso!\n')); 
                        (Sexo=1,IND>=20,IND<25,write('usted está en una buena condicion!\n'));
                        (Sexo=1,IND>=25,IND<30,write('usted tiene ligero sobrepeso!\n'));
                        (Sexo=1,IND>=30,IND<40,write('usted tiene obesidad severa!\n'));
                        (Sexo=1,IND>=40,write('usted tiene obesidad morbida!\n'));
                        
                        (Sexo=2,IND<16,write('usted tiene desnutricion!'));
                        (Sexo=2,IND>=16,IND<20,write('usted tiene bajo peso!\n')); 
                        (Sexo=2,IND>=20,IND<24,write('usted está en una buena condicion!\n'));
                        (Sexo=2,IND>=24,IND<29,write('usted tiene ligero sobrepeso!\n'));
                        (Sexo=2,IND>=29,IND<37,write('usted tiene obesidad severa!\n'));
                        (Sexo=2,IND>=37,write('usted tiene obesidad morbida!\n'))
                  ).
