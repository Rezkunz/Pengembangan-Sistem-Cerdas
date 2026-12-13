!count.

+greeting(M)[source(A)]
    <- .print("I received ",M," from ",A).

// Naikkan counter tiap 2 detik.
+!count
    <- inc;
       .wait(2000);
       !count.

// Jalan otomatis setiap nilai counter berubah.
+count(X)
    <- .print("counter = ",X).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
