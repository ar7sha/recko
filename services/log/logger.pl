use strict;
use warnings;
use MIME::Base64;

$| = 1;

my %lastlinecache = ();

sub parser {

    # write(logtext,name)
    # readlast(name)
    # show(name)
    my $line1 = $_[0];
    if ( $line1 =~ /write\(.*\)/ ) {
        $line1 =~ s/write//;
        $line1 =~ s/\(//;
        $line1 =~ s/\)//;
        wrrite( decode_base64($line1) );
    }
    elsif ( $line1 =~ /readlast\(.*\)/ ) {
        $line1 =~ s/readlast//;
        $line1 =~ s/\(//;
        $line1 =~ s/\)//;
        lastline($line1);
    }
    elsif ( $line1 =~ /show\(.*\)/ ) {
        $line1 =~ s/show//;
        $line1 =~ s/\(//;
        $line1 =~ s/\)//;
        show($line1);
    }
}

sub show {
    my $name = $_[0];
    open my $f, '<', "logs/$name"
      or do { print "failed:can't open: $!\n"; return; };
    print "start list\n";
    while (<$f>) {
        print $_;
    }
    print "\nlist end\n";
    close $f;
    print "ok\n";
}

sub readlast {
    my $name = $_[0];
    open my $fh, '<', "logs/$name"
      or do { print "failed:can't open: $!\n"; return; };
    my $last_line;
    while (<$fh>) {
        $last_line = $_;
    }
    close $fh;

    chomp $last_line;
    return $last_line;
}

sub lastline {
    my $last_line = "";
    if (!exists $lastlinecache{$_[0]} ) {
        $last_line = readlast( $_[0] );
    }
    else {
        $last_line = $lastlinecache{ $_[0] };
    }
    print $last_line, "\n";
    print "ok\n";
}

sub wrrite {
    my @arg  = split /,/, $_[0];
    my $name = $arg[1];
    my $path = "logs/$name";
    open( my $log, ">>", $path )
      or do { print "failed:can't open: $!\n"; return; };
    print $log $arg[0], "\n";
    close($log);
    $lastlinecache{$name} = $arg[0];
    print "ok\n";
}
while ( my $line = <STDIN> ) {
    chomp($line);

    if ( $line eq "EXIT" ) {
        print "Bye\n";
        last;
    }

    parser($line);
}
