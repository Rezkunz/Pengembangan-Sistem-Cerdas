// Initial goal
!count.

// React to greeting message from another agent
+greeting(M)[source(A)]
    <- .print("I received ",M," from ",A).

// Increment shared Counter artifact
+!count
    <- inc;
       .wait(2000);
       !count.

// React to observable property count changes from Counter artifact
+count(X)
    <- .print("counter = ",X).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
