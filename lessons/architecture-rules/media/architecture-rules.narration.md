# Narration: architecture rules

One item per scene of [architecture-rules.scenes](architecture-rules.scenes). The intro and closing slides have their
own narration, in [architecture-rules.slides.md](architecture-rules.slides.md). Written to be spoken.

1. Step one. Add ArchUnit to the version catalogue.
2. Step two. Add it as a test dependency of the lesson. There is nothing to configure: ArchUnit is an ordinary library,
   used from ordinary tests.
3. Here is the code under test, the shop's admin page as it is today. It shows how many orders there are. The
   highlighted lines give the page a store from the storage layer, handed in when the page is made, and kept in a
   field.
4. To get the number, the page asks that store directly, skipping the service layer and the shop's rules. The answer
   is still right. A review can easily miss it. But every shortcut like this makes the next change harder, and in old
   code, shortcuts pile up quietly.
5. These are ordinary unit tests. The test makes a store, and a service on top of it. Then it places two orders
   through the service.
6. Then come the checks. Today's page says there are 2 orders, and so does the fixed page. A second test checks that
   the service refuses an order worth nothing. Every check asks what the code answers. None asks how the page got its
   number, so the tests pass either way.
7. Next, the architecture rule: a test of how the code is put together, rather than what it does. First, ArchUnit
   imports the compiled classes of each layer's package. For the web layer, it takes the version of the page we chose
   to run.
8. The rule names three layers, web, service and storage, each by its package.
9. Below the layers, it says who may use each one. Nothing may use the web layer. The web layer may use the service. And only the
   service may reach storage. The last line hands the result to a small helper of the lesson's own, which only
   shortens the package names in ArchUnit's report.
10. We run the tests against the page as it is today. The unit tests pass. The rule fails, and names every place the web
    layer reaches into storage: the constructor, the field, and the method call.
11. Now the page that asks the service layer instead. We run the same tests. [pause 1s] Every rule holds.
