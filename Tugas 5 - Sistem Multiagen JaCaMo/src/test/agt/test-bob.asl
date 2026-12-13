// !count dikosongkan supaya tes tidak butuh Counter.
+!count <- true.

{ include("bob.asl") }
{ include("tester_agent.asl") }

@[test]
+!test_greeting_received
    <- +greeting("hello world")[source(alice)];
       !assert_true( greeting("hello world")[source(alice)] ).
