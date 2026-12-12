// Unit test for bob.asl greeting belief reaction

// Override !count before including bob.asl so it does not call Counter.inc in unit test
+!count <- true.

{ include("bob.asl") }
{ include("tester_agent.asl") }

@[test]
+!test_greeting_received
    <- +greeting("hello world")[source(alice)];
       !assert_true( greeting("hello world")[source(alice)] ).
