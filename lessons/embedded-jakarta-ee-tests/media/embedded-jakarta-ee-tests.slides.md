# Slides: embedded Jakarta EE tests

Sources: weld.cdi-spec.org (Weld, the reference implementation of CDI, Apache 2.0 licence, used in WildFly and other
servers); github.com/weld/weld-testing (weld-junit5); jakarta.ee (CDI, first released as part of Java EE 6 in
2009; the CDI specification: a bean with no qualifier has @Default, and so does an injection point that names none;
normal-scoped beans are reached through a client proxy).

## intro: Embedded Jakarta EE tests
- The problem: the checkout charges 5% VAT, not 20%
- The fix: let the real wiring build it
- The tool: Weld, with its JUnit support
Picture: road
Say: Let's look at testing Jakarta EE code with its real wiring, in a small container started inside the test. Weld is
  the container that wires a Jakarta EE application's parts together. We'll see a checkout that charges the wrong VAT.
  Then Weld's JUnit support builds the checkout as the server would.

## intro: Our example: VAT at the checkout
- The checkout adds VAT to a net price
- The standard rate is 20%, marked as standard
- A reduced rate of 5%, added later, with no mark
Picture: tag
Say: Our example is a checkout that adds VAT to a net price. The standard rate is 20%, marked as standard. That mark
  arrived with a reduced rate of 5%. The reduced rate has no mark.

## intro: Why the checkout charges 5%
- The checkout asks for a tax rate, without saying which
- The container hands it the only rate with no mark
- Since the reduced rate arrived, that's 5%
- The unit test hands in the rate itself, so it passes
Picture: magnifier
Say: So why does the checkout charge 5 percent? [pause 1600ms] The checkout asks for a tax rate, without saying which
  one. The container decides what it gets. When the reduced rate arrived, the team marked the standard rate, to tell the
  two apart. Now the only rate with no mark is the reduced one, so that's the one the container hands over. A sale of
  10 euros comes to 10 euros 50, not 12 euros. And the unit test passes, because it hands the checkout the standard
  rate itself.

## intro: CDI wires the parts together
- CDI: Contexts and Dependency Injection
- A class asks for what it needs, and the container supplies it
- A qualifier asks for one bean by name, such as @Standard
- Weld is the container inside WildFly and other servers
Picture: layers
Say: CDI is short for Contexts and Dependency Injection. It's the part of Jakarta EE that wires an application's parts
  together. Each part is called a bean. A class asks for what it needs, and the container supplies it. A qualifier is
  an annotation that asks for one bean by name, such as the standard rate. Weld is the container that does this wiring
  inside WildFly and other application servers.

## intro: Weld, inside a JUnit test
- Weld's JUnit support starts Weld for each test
- The test lists the classes to wire
- It asks Weld for a bean, wired as the server would
- No server to deploy to, and it starts in seconds
Picture: robot
Say: Weld's JUnit support starts Weld inside the test, once for each test. The test lists the classes Weld should wire.
  Then it asks Weld for a bean, and gets it wired just as the server would wire it. There's no server to deploy to, and
  Weld starts in seconds.

## intro: What the test by hand covers
- Only the checkout, inside the frame
- The test picks the rate, and hands it in
- The container never runs
Diagram: The test by hand
Say: Here's the test by hand. Only the checkout is inside the frame. The test builds it, and hands it the standard rate
  itself. So the test checks the sums, but the container never runs. Whatever rate the server would choose, this test
  can't tell.

## intro: What the container test covers
- The checkout, the container and both rates, inside the frame
- Weld starts inside the test
- It picks the rate, as the server does
Diagram: The test in a container
Say: Now the test in a container. The checkout, the container and both rates are all inside the frame. Weld starts
  inside the test, and picks the rate just as the server does. So when the checkout gets the reduced rate, the test
  fails.

Include: how-we-build

## closing: When to use embedded tests
- For old Java EE and Jakarta EE code: CDI beans, and EJBs with Weld's extra support
- Before adding a bean that could change which bean other code is given
- Keep server-level tests for what truly needs the server: security, transactions across systems
Picture: map
Say: When should you use embedded tests? [pause 1600ms] For old Java EE and Jakarta EE code: CDI beans, and EJBs
  too, with Weld's extra support. Use them before adding any bean that could change what others get. And keep the slow
  server tests for what truly needs a server.

## closing: Where Weld came from
- CDI arrived with Java EE 6, in 2009, and lives on in Jakarta EE
- Weld is its reference implementation, inside WildFly and other servers
- weld-junit brings it into JUnit tests
Picture: book
Say: CDI arrived with Java EE six, in 2009, and lives on in Jakarta EE. Weld is its reference implementation, the one
  inside WildFly and other servers. And the Weld team's JUnit support brings it into ordinary tests.

## closing: Find out more
- https://weld.cdi-spec.org — Weld
- https://github.com/weld/weld-testing — Weld's JUnit support
- {lessons-repo}/tree/main/lessons/embedded-jakarta-ee-tests — run this lesson yourself: its test code and examples
- Exercise: add a third rate with no mark, and see what the container does; the README has the steps and the answer
Picture: globe
Say: To find out more, start with the Weld site, and its testing project. The links on screen also take you to this
  lesson's test code and examples, to run yourself. And try the exercise in the README: add a zero rate with no mark,
  and check the checkout still charges the standard rate.
