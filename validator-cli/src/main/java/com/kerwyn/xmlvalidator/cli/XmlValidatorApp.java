package com.kerwyn.xmlvalidator.cli;

import picocli.CommandLine;

@CommandLine.Command(
        name = "xml-validator",
        subcommands = {ValidateCommand.class},
        mixinStandardHelpOptions = true,
        version = "xml-validator 1.0.0",
        description = "Validate XML documents against XSD schemas"
)
public class XmlValidatorApp implements Runnable {

    @Override
    public void run() {
        new CommandLine(this).usage(System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new XmlValidatorApp()).execute(args);
        System.exit(exitCode);
    }
}
