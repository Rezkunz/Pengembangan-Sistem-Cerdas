!say_hello.
!count.

// Kirim salam ke pemegang role2, siapa pun namanya.
+!say_hello
    <- .wait(play(Ag,role2,_));
       .send(Ag,tell,greeting("hello world")).

// Naikkan counter tiap 1 detik.
+!count
    <- inc_get(1,NewValue);
       .print("I've got the unique value of ",NewValue);
       .wait(1000);
       !count.

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
