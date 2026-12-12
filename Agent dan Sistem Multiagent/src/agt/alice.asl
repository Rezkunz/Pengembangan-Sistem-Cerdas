// Initial goals
!say_hello.
!count.

// Send greeting to whichever agent plays role2 in the organisation
+!say_hello
    <- .wait(play(Ag,role2,_));
       .send(Ag,tell,greeting("hello world")).

// Increment shared Counter artifact and print unique value
+!count
    <- inc_get(1,NewValue);
       .print("I've got the unique value of ",NewValue);
       .wait(1000);
       !count.

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
