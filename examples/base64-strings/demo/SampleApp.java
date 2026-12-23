public final class SampleApp {
  public static String greeting() {
    return "Hello from qProtect!";
  }

  public static String international() {
    return "Grüße aus Berlin • こんにちは 🌍";
  }

  // The sample project excludes this method so its literal stays readable in javap.
  public static String plain() {
    return "This line stays plain.";
  }

  public static String status(boolean ready) {
    return ready ? "Ready to go" : "Still loading";
  }

  public static void main(String[] args) {
    System.out.println(greeting());
    System.out.println(international());
    System.out.println(plain());
    System.out.println(status(args.length == 0));
  }
}
