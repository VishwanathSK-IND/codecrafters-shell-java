import java.util.Scanner;
import java.io.File;

public class Main {

    public static String findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        if (pathEnv == null) {
            return null;
        }

        String[] directories = pathEnv.split(File.pathSeparator);

        for (String dir : directories) {
            File file = new File(dir, command);

            if (file.exists() && file.isFile() && file.canExecute()) {
                return file.getAbsolutePath();
            }
        }

        return null;
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.print("$ ");
            String input = scanner.nextLine();

            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split(" ", 2);

            if (parts[0].equals("exit")) {
                break;
            }

            else if (parts[0].equals("echo")) {
                if (parts.length > 1) {
                    System.out.println(parts[1]);
                } else {
                    System.out.println();
                }
            }

            else if (parts[0].equals("type")) {

                if (parts.length < 2) {
                    continue;
                }

                String command = parts[1];

                if (command.equals("echo")
                        || command.equals("exit")
                        || command.equals("type")
                        || command.equals("pwd")) {

                    System.out.println(command + " is a shell builtin");
                } else {

                    String executablePath = findExecutable(command);

                    if (executablePath != null) {
                        System.out.println(command + " is " + executablePath);
                    } else {
                        System.out.println(command + ": not found");
                    }
                }
            }

            else if (parts[0].equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
            }

            else {

                String executablePath = findExecutable(parts[0]);

                if (executablePath != null) {

                    try {

                        String[] userArgs = input.split(" ");

                        userArgs[0] = executablePath;

                        ProcessBuilder pb = new ProcessBuilder(userArgs);
                        pb.inheritIO();

                        Process process = pb.start();
                        process.waitFor();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else {
                    System.out.println(input + ": command not found");
                }
            }
        }

        scanner.close();
    }
}


